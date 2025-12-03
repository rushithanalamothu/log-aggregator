# Log Aggregator

A command-line application for parsing and aggregating log files. The application classifies logs into different categories (APM, Application, Request) and generates aggregated statistics in JSON format.

## Features

- **APM Logs**: Aggregates application performance metrics (CPU, memory, disk usage, etc.) with minimum, median, average, and maximum values
- **Application Logs**: Counts logs by severity level (ERROR, WARNING, INFO, DEBUG)
- **Request Logs**: Analyzes API requests with response time statistics and HTTP status code counts per route
- **Extensible Design**: Easily add support for new log types and file formats

## Requirements

- Python 3.7 or higher
- No external dependencies (uses Python standard library only)

## Installation

1. Clone or download this repository
2. Ensure Python 3.7+ is installed on your system

## Usage

Run the log aggregator with the `--file` argument:

```bash
python log_aggregator.py --file <input_file.txt>
```

Or make it executable:

```bash
chmod +x log_aggregator.py
./log_aggregator.py --file <input_file.txt>
```

### Example

```bash
python log_aggregator.py --file sample_logs.txt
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
        "minimum": 60,
        "median": 78,
        "average": 77,
        "max": 90
    },
    "memory_usage_percent": {
        "minimum": 5,
        "median": 10,
        "average": 13.5,
        "max": 78
    }
}
```

### 2. `application.json`
Contains count of logs by severity level:

```json
{
    "ERROR": 2,
    "INFO": 3,
    "DEBUG": 1,
    "WARNING": 1
}
```

### 3. `request.json`
Contains response time statistics and status code counts per API route:

```json
{
    "/api/update": {
        "response_times": {
            "min": 200,
            "50_percentile": 200,
            "90_percentile": 200,
            "95_percentile": 200,
            "99_percentile": 200,
            "max": 200
        },
        "status_codes": {
            "2XX": 1,
            "4XX": 0,
            "5XX": 0
        }
    }
}
```

## Project Structure

```
log-aggregator/
├── log_aggregator.py           # Main entry point
├── parsers/
│   ├── __init__.py
│   └── log_parser.py           # Log classification logic
├── aggregators/
│   ├── __init__.py
│   ├── apm_aggregator.py       # APM metrics aggregation
│   ├── application_aggregator.py  # Application log aggregation
│   └── request_aggregator.py   # Request log aggregation
├── requirements.txt
├── README.md
└── sample_logs.txt             # Sample log file for testing
```

## Error Handling

- Invalid or corrupted log lines are silently ignored
- The application validates that the input file exists and has a `.txt` extension
- Output files are created even when no logs of a certain type are found (as empty objects/arrays)

## Extending the Application

### Adding a New Log Type

1. Create a new aggregator in `aggregators/` directory
2. Add classification logic in `parsers/log_parser.py`
3. Update `log_aggregator.py` to use the new aggregator
4. Add a new output file generation

### Adding Support for Different File Formats

1. Create a new parser module for the format (e.g., `csv_parser.py`, `json_parser.py`)
2. Implement the same interface as `LogParser`
3. Update the main application to detect and use the appropriate parser

## License

This project is provided as-is for educational and commercial use.

