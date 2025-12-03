# Log Aggregator - Usage Guide

## Quick Start

```bash
python3 log_aggregator.py --file sample_logs.txt
```

Or if you made it executable:

```bash
./log_aggregator.py --file sample_logs.txt
```

## Command-Line Arguments

- `--file <filename.txt>` (required): Path to the input log file. Must have `.txt` extension.

## Examples

### Basic Usage

```bash
python3 log_aggregator.py --file sample_logs.txt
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

### View Help

```bash
python3 log_aggregator.py --help
```

## Output Files

The application generates three JSON files:

### 1. apm.json - APM Metrics

Contains aggregated performance metrics grouped by metric name:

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

**Metrics Included:**
- `minimum`: Lowest value observed
- `median`: Middle value (50th percentile)
- `average`: Mean of all values
- `max`: Highest value observed

### 2. application.json - Application Logs

Contains count of logs by severity level:

```json
{
    "DEBUG": 1,
    "ERROR": 2,
    "INFO": 3,
    "WARNING": 1
}
```

**Levels Tracked:**
- ERROR
- WARNING
- INFO
- DEBUG
- Any other custom levels in your logs

### 3. request.json - Request Logs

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

**Response Time Metrics:**
- `min`: Fastest response time
- `50_percentile`: Median response time
- `90_percentile`: 90% of requests were faster than this
- `95_percentile`: 95% of requests were faster than this
- `99_percentile`: 99% of requests were faster than this
- `max`: Slowest response time

**Status Code Categories:**
- `2XX`: Success responses (200-299)
- `4XX`: Client errors (400-499)
- `5XX`: Server errors (500-599)

## Log Format Requirements

### APM Logs
Must contain both `metric` and `value` keys:
```
timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
```

### Application Logs
Must contain `level` key:
```
timestamp=2024-02-24T16:22:20Z level=INFO message="Scheduled maintenance starting" host=webserver1
```

### Request Logs
Must contain all four keys: `request_method`, `request_url`, `response_status`, `response_time_ms`:
```
timestamp=2024-02-24T16:22:25Z request_method=POST request_url="/api/update" response_status=202 response_time_ms=200 host=webserver1
```

## Error Handling

### Invalid File Extension
```bash
$ python3 log_aggregator.py --file logs.log
Error: Input file must have .txt extension
```

### File Not Found
```bash
$ python3 log_aggregator.py --file missing.txt
Error: File 'missing.txt' not found
```

### Corrupted Log Lines
Corrupted or invalid log lines are silently ignored. The application will continue processing valid logs.

## Edge Cases

### Empty File
If the input file is empty or contains no valid logs, the application will still generate all three output files with empty objects:

```json
{}
```

### Single Log Entry
The application correctly handles files with only one log entry, calculating statistics appropriately.

### Mixed Valid and Invalid Logs
The application processes all valid logs and ignores invalid ones without error messages.

## Tips

1. **Check Output**: Always verify the output files after running the aggregator
2. **Log Format**: Ensure your logs follow the key=value format
3. **File Extension**: Remember that input files must have `.txt` extension
4. **Backup**: The application overwrites existing output files, so backup if needed

## Troubleshooting

**Problem**: No output files generated
- **Solution**: Check that the input file exists and has `.txt` extension

**Problem**: Empty output files
- **Solution**: Verify that your log entries match the required format for each log type

**Problem**: Some logs not counted
- **Solution**: Check that log lines contain all required keys for their type

