# Log Aggregator

A Java-based command-line application for parsing and aggregating log files with comprehensive JUnit test coverage. The application classifies logs into different categories (APM, Application, Request) and generates aggregated statistics in JSON format.

## Features

- **APM Logs**: Aggregates application performance metrics (CPU, memory, disk usage, etc.) with minimum, median, average, and maximum values
- **Application Logs**: Counts logs by severity level (ERROR, WARNING, INFO, DEBUG)
- **Request Logs**: Analyzes API requests with response time statistics (percentiles: 50th, 90th, 95th, 99th) and HTTP status code counts per route
- **Extensible Design**: Modular architecture with strategy pattern for easy addition of new log types
- **Comprehensive Testing**: 48 JUnit 5 tests covering parsing, aggregation, and integration scenarios

## Requirements

- Java 8 or higher
- Maven 3.6+ (for building from source)

## Building the Project

```bash
mvn clean package
```

This creates an executable JAR file: `target/log-aggregator-1.0.0-jar-with-dependencies.jar`

## Running Tests

```bash
mvn test
```

Test coverage includes:
- **LogLineParserTest** (17 tests): Parsing key-value pairs, quoted messages, corrupted lines
- **APMAggregatorTest** (8 tests): Min, median, average, max calculations
- **RequestAggregatorTest** (13 tests): Percentile calculations and status code buckets
- **ApplicationAggregatorTest** (3 tests): Severity level counting
- **LogAggregatorIntegrationTest** (7 tests): End-to-end workflow validation

## Usage

Run the log aggregator with the `--file` argument:

```bash
java -jar target/log-aggregator-1.0.0-jar-with-dependencies.jar --file <input_file.txt>
```

### Example

```bash
java -jar target/log-aggregator-1.0.0-jar-with-dependencies.jar --file sample_logs.txt
```

Output:
```
Reading log file: sample_logs.txt
Parsed logs: 7 APM, 7 Application, 7 Request
✓ Successfully generated output files:
  - apm.json
  - application.json
  - request.json
```

## Input Format

The application expects a `.txt` file with key-value pairs in the format:

```
key1=value1 key2=value2 key3=value3
```

### Log Types

**APM Logs** - Must contain `metric` and `value` keys:
```
timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
```

**Application Logs** - Must contain `level` key:
```
timestamp=2024-02-24T16:22:20Z level=INFO message="Scheduled maintenance starting" host=webserver1
```

**Request Logs** - Must contain `request_method`, `request_url`, `response_status`, and `response_time_ms` keys:
```
timestamp=2024-02-24T16:22:25Z request_method=POST request_url="/api/update" response_status=202 response_time_ms=200 host=webserver1
```

## Output

The application generates three JSON files in the current directory:

### 1. `apm.json`
Contains aggregated metrics with minimum, median, average, and maximum values:

```json
{
    "cpu_usage_percent": {
        "minimum": 65.0,
        "median": 68.5,
        "average": 68.5,
        "max": 72.0
    },
    "memory_usage_percent": {
        "minimum": 85.0,
        "median": 87.5,
        "average": 87.5,
        "max": 90.0
    }
}
```

### 2. `application.json`
Contains count of logs by severity level:

```json
{
    "DEBUG": 1,
    "ERROR": 2,
    "INFO": 3,
    "WARNING": 1
}
```

### 3. `request.json`
Contains response time statistics and status code counts per API route:

```json
{
    "/api/status": {
        "response_times": {
            "min": 100.0,
            "50_percentile": 150.0,
            "90_percentile": 300.0,
            "95_percentile": 300.0,
            "99_percentile": 300.0,
            "max": 300.0
        },
        "status_codes": {
            "2XX": 3,
            "4XX": 0,
            "5XX": 1
        }
    }
}
```

## Project Structure

```
log-aggregator/
├── pom.xml
├── src/
│   ├── main/java/com/logaggregator/
│   │   ├── LogAggregator.java           # Main CLI application
│   │   ├── model/
│   │   │   ├── LogEntry.java            # Log entry model
│   │   │   └── LogType.java             # Log type enum
│   │   ├── parser/
│   │   │   └── LogLineParser.java       # Log classification logic
│   │   └── aggregator/
│   │       ├── LogAggregatorStrategy.java   # Strategy interface
│   │       ├── APMAggregator.java           # APM metrics aggregation
│   │       ├── ApplicationAggregator.java   # Application log aggregation
│   │       └── RequestAggregator.java       # Request log aggregation
│   └── test/java/com/logaggregator/
│       ├── parser/
│       │   └── LogLineParserTest.java
│       ├── aggregator/
│       │   ├── APMAggregatorTest.java
│       │   ├── ApplicationAggregatorTest.java
│       │   └── RequestAggregatorTest.java
│       └── LogAggregatorIntegrationTest.java
├── sample_logs.txt
└── README.md
```

## Architecture

The application uses a modular, extensible architecture:

- **Strategy Pattern**: `LogAggregatorStrategy` interface allows easy addition of new aggregator types
- **Model-View-Controller**: Separation of concerns with models, parsers, and aggregators
- **Single Responsibility**: Each class has one clear purpose
- **Open-Closed Principle**: Open for extension (new log types) but closed for modification

## Error Handling

- Invalid or corrupted log lines are silently ignored
- The application validates that the input file exists and has a `.txt` extension
- Output files are created even when no logs of a certain type are found (as empty JSON objects)
- Detailed error messages for file I/O issues

## Dependencies

- **Gson 2.10.1**: JSON processing
- **JUnit Jupiter 5.9.3**: Unit testing framework

## Development

### Adding a New Log Type

1. Create a new aggregator implementing `LogAggregatorStrategy` in `aggregator/` package
2. Add classification logic in `LogLineParser.classifyLog()`
3. Update `LogAggregator` main class to use the new aggregator
4. Add corresponding JUnit tests

### Adding Support for Different File Formats

1. Create a new parser implementing the same interface as `LogLineParser`
2. Implement format-specific parsing logic
3. Update the main application to detect and use the appropriate parser
4. Add comprehensive test coverage

## License

This project is provided as-is for educational and commercial use.
