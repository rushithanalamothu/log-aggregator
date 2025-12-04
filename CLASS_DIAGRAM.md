# Class Diagram - Log Aggregator

## Design Pattern: Strategy Pattern

The Log Aggregator uses the **Strategy Pattern** to enable different aggregation strategies for different log types (APM, Application, Request).

---

## UML Class Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          <<enumeration>>                                 │
│                             LogType                                      │
├─────────────────────────────────────────────────────────────────────────┤
│ + APM                                                                    │
│ + APPLICATION                                                            │
│ + REQUEST                                                                │
│ + UNKNOWN                                                                │
└─────────────────────────────────────────────────────────────────────────┘


┌─────────────────────────────────────────────────────────────────────────┐
│                             LogEntry                                     │
├─────────────────────────────────────────────────────────────────────────┤
│ - fields: Map<String, String>                                           │
│ - type: LogType                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│ + LogEntry(fields: Map<String,String>, type: LogType)                   │
│ + getFields(): Map<String, String>                                      │
│ + getField(key: String): String                                         │
│ + getType(): LogType                                                     │
│ + hasField(key: String): boolean                                        │
│ + getFieldOrDefault(key: String, defaultValue: String): String          │
│ + toString(): String                                                     │
└─────────────────────────────────────────────────────────────────────────┘
                                    △
                                    │
                                    │ uses
                                    │
┌─────────────────────────────────────────────────────────────────────────┐
│                          LogLineParser                                   │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
├─────────────────────────────────────────────────────────────────────────┤
│ + parseLine(line: String): LogEntry                                     │
│ + parseKeyValuePairs(line: String): Map<String, String>                 │
│ + classifyLog(fields: Map<String,String>): LogType                      │
└─────────────────────────────────────────────────────────────────────────┘
                                    △
                                    │
                                    │ uses
                                    │


┌─────────────────────────────────────────────────────────────────────────┐
│                    <<interface>>                                         │
│                 LogAggregatorStrategy                                    │
├─────────────────────────────────────────────────────────────────────────┤
│ + aggregate(logs: List<LogEntry>): JsonElement                          │
└─────────────────────────────────────────────────────────────────────────┘
                        △           △           △
                        │           │           │
        ┌───────────────┘           │           └──────────────┐
        │                           │                          │
        │ implements                │ implements               │ implements
        │                           │                          │
        │                           │                          │
┌───────────────────┐    ┌──────────────────────┐    ┌─────────────────────┐
│  APMAggregator    │    │ApplicationAggregator │    │ RequestAggregator   │
├───────────────────┤    ├──────────────────────┤    ├─────────────────────┤
│                   │    │                      │    │                     │
├───────────────────┤    ├──────────────────────┤    ├─────────────────────┤
│+ aggregate()      │    │+ aggregate()         │    │+ aggregate()        │
│+ calculateStats() │    │                      │    │+ calculatePercentile│
└───────────────────┘    └──────────────────────┘    └─────────────────────┘
        △                           △                          △
        │                           │                          │
        └───────────────┬───────────┴──────────────┬───────────┘
                        │                          │
                        │ uses (composition)       │
                        │                          │
┌─────────────────────────────────────────────────────────────────────────┐
│                          LogAggregator                                   │
├─────────────────────────────────────────────────────────────────────────┤
│ - parser: LogLineParser                                                  │
│ - apmAggregator: APMAggregator                                          │
│ - applicationAggregator: ApplicationAggregator                          │
│ - requestAggregator: RequestAggregator                                  │
│ - gson: Gson                                                             │
├─────────────────────────────────────────────────────────────────────────┤
│ + LogAggregator()                                                        │
│ + main(args: String[]): void                                            │
│ + processFile(inputFile: String): void                                  │
│ - writeJsonOutput(filename: String, data: JsonElement): void            │
│ + getParser(): LogLineParser                                            │
│ + getApmAggregator(): APMAggregator                                     │
│ + getApplicationAggregator(): ApplicationAggregator                     │
│ + getRequestAggregator(): RequestAggregator                             │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Mermaid Diagram

```mermaid
classDiagram
    class LogType {
        <<enumeration>>
        APM
        APPLICATION
        REQUEST
        UNKNOWN
    }
    
    class LogEntry {
        -Map~String,String~ fields
        -LogType type
        +LogEntry(fields, type)
        +getFields() Map~String,String~
        +getField(key) String
        +getType() LogType
        +hasField(key) boolean
        +getFieldOrDefault(key, defaultValue) String
        +toString() String
    }
    
    class LogLineParser {
        +parseLine(line) LogEntry
        +parseKeyValuePairs(line) Map~String,String~
        +classifyLog(fields) LogType
    }
    
    class LogAggregatorStrategy {
        <<interface>>
        +aggregate(logs) JsonElement
    }
    
    class APMAggregator {
        +aggregate(logs) JsonElement
        +calculateStatistics(values) JsonObject
    }
    
    class ApplicationAggregator {
        +aggregate(logs) JsonElement
    }
    
    class RequestAggregator {
        +aggregate(logs) JsonElement
        +calculatePercentile(values, percentile) double
    }
    
    class LogAggregator {
        -LogLineParser parser
        -APMAggregator apmAggregator
        -ApplicationAggregator applicationAggregator
        -RequestAggregator requestAggregator
        -Gson gson
        +LogAggregator()
        +main(args) void
        +processFile(inputFile) void
        -writeJsonOutput(filename, data) void
        +getParser() LogLineParser
        +getApmAggregator() APMAggregator
        +getApplicationAggregator() ApplicationAggregator
        +getRequestAggregator() RequestAggregator
    }
    
    LogEntry --> LogType : uses
    LogLineParser --> LogEntry : creates
    LogLineParser --> LogType : uses
    
    LogAggregatorStrategy <|.. APMAggregator : implements
    LogAggregatorStrategy <|.. ApplicationAggregator : implements
    LogAggregatorStrategy <|.. RequestAggregator : implements
    
    LogAggregator *-- LogLineParser : composition
    LogAggregator *-- APMAggregator : composition
    LogAggregator *-- ApplicationAggregator : composition
    LogAggregator *-- RequestAggregator : composition
    
    LogAggregator --> LogEntry : processes
```

---

## Design Pattern Details

### **Strategy Pattern**

**Intent:** Define a family of algorithms (aggregation strategies), encapsulate each one, and make them interchangeable.

#### Pattern Components:

1. **Strategy Interface:** `LogAggregatorStrategy`
   - Defines the common interface for all aggregation strategies
   - Method: `aggregate(List<LogEntry> logs): JsonElement`

2. **Concrete Strategies:**
   - `APMAggregator` - Aggregates performance metrics (min, median, average, max)
   - `ApplicationAggregator` - Counts logs by severity level
   - `RequestAggregator` - Calculates response time percentiles and status codes

3. **Context:** `LogAggregator`
   - Maintains references to all strategy objects
   - Uses composition to hold strategy instances
   - Delegates aggregation work to appropriate strategy

#### Benefits:

✅ **Open/Closed Principle:** Open for extension (add new log types), closed for modification

✅ **Single Responsibility:** Each aggregator handles one type of log

✅ **Dependency Inversion:** LogAggregator depends on abstraction (interface), not concrete classes

✅ **Easy Testing:** Each strategy can be tested independently

✅ **Flexibility:** New aggregation strategies can be added without modifying existing code

---

## Relationships

### Composition (Strong "has-a")
- `LogAggregator` **has-a** `LogLineParser` (composition)
- `LogAggregator` **has-a** `APMAggregator` (composition)
- `LogAggregator` **has-a** `ApplicationAggregator` (composition)
- `LogAggregator` **has-a** `RequestAggregator` (composition)

### Implementation (Interface realization)
- `APMAggregator` **implements** `LogAggregatorStrategy`
- `ApplicationAggregator` **implements** `LogAggregatorStrategy`
- `RequestAggregator` **implements** `LogAggregatorStrategy`

### Association ("uses")
- `LogLineParser` **creates** `LogEntry` objects
- `LogEntry` **uses** `LogType` enum
- `LogAggregator` **processes** `LogEntry` objects

### Dependency
- All aggregators **depend on** `LogEntry` and `JsonElement`

---

## Class Responsibilities

| Class | Responsibility |
|-------|----------------|
| **LogType** | Enumerate log types (APM, APPLICATION, REQUEST, UNKNOWN) |
| **LogEntry** | Encapsulate parsed log data with fields and type |
| **LogLineParser** | Parse raw log lines and classify them by type |
| **LogAggregatorStrategy** | Define contract for aggregation strategies |
| **APMAggregator** | Aggregate APM metrics with statistical calculations |
| **ApplicationAggregator** | Count application logs by severity level |
| **RequestAggregator** | Aggregate request logs with percentiles and status codes |
| **LogAggregator** | Orchestrate parsing, aggregation, and output generation |

---

## Sequence of Operations

```
User → LogAggregator.main()
         ↓
    LogAggregator.processFile()
         ↓
    LogLineParser.parseLine()
         ↓
    LogEntry (classified by type)
         ↓
    Strategy.aggregate()
    ├── APMAggregator.aggregate()
    ├── ApplicationAggregator.aggregate()
    └── RequestAggregator.aggregate()
         ↓
    JSON Output Files
    ├── apm.json
    ├── application.json
    └── request.json
```

---

## How to Extend

### Adding a New Log Type (e.g., SecurityLog):

1. **Add enum value** to `LogType`:
   ```java
   SECURITY
   ```

2. **Update classification** in `LogLineParser.classifyLog()`:
   ```java
   if (fields.containsKey("security_event")) {
       return LogType.SECURITY;
   }
   ```

3. **Create new strategy**:
   ```java
   public class SecurityAggregator implements LogAggregatorStrategy {
       @Override
       public JsonElement aggregate(List<LogEntry> logs) {
           // Implementation
       }
   }
   ```

4. **Add to LogAggregator**:
   ```java
   private final SecurityAggregator securityAggregator;
   
   public LogAggregator() {
       this.securityAggregator = new SecurityAggregator();
   }
   ```

5. **Use in processFile()**:
   ```java
   JsonElement securityResult = securityAggregator.aggregate(securityLogs);
   writeJsonOutput("security.json", securityResult);
   ```

**No existing code needs modification!** ✅

---

## Design Principles Applied

1. ✅ **SOLID Principles**
   - **S**ingle Responsibility: Each class has one clear purpose
   - **O**pen/Closed: Open for extension, closed for modification
   - **L**iskov Substitution: Any strategy can replace another
   - **I**nterface Segregation: Clean, focused interface
   - **D**ependency Inversion: Depend on abstractions, not concrete classes

2. ✅ **Encapsulation**
   - Private fields with controlled access
   - Defensive copying in LogEntry

3. ✅ **Composition over Inheritance**
   - LogAggregator uses composition to hold strategies

4. ✅ **Separation of Concerns**
   - Parsing separate from aggregation
   - Each aggregator handles its own logic

