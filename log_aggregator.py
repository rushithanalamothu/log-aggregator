#!/usr/bin/env python3
"""
Log Aggregator - Command-line application for parsing and aggregating logs
"""
import argparse
import json
import sys
from pathlib import Path
from typing import Dict, List, Any

from parsers.log_parser import LogParser
from aggregators.apm_aggregator import APMAggregator
from aggregators.application_aggregator import ApplicationAggregator
from aggregators.request_aggregator import RequestAggregator


def main():
    """Main entry point for the log aggregator application"""
    parser = argparse.ArgumentParser(description='Parse and aggregate log files')
    parser.add_argument('--file', required=True, help='Input log file path (must be .txt file)')
    
    args = parser.parse_args()
    
    # Validate input file
    input_file = Path(args.file)
    if not input_file.exists():
        print(f"Error: File '{args.file}' not found", file=sys.stderr)
        sys.exit(1)
    
    if input_file.suffix != '.txt':
        print(f"Error: Input file must have .txt extension", file=sys.stderr)
        sys.exit(1)
    
    # Parse logs
    print(f"Reading log file: {args.file}")
    log_parser = LogParser()
    
    try:
        with open(input_file, 'r', encoding='utf-8') as f:
            for line_num, line in enumerate(f, 1):
                line = line.strip()
                if line:  # Skip empty lines
                    log_parser.parse_line(line, line_num)
    except Exception as e:
        print(f"Error reading file: {e}", file=sys.stderr)
        sys.exit(1)
    
    # Get classified logs
    apm_logs = log_parser.get_apm_logs()
    application_logs = log_parser.get_application_logs()
    request_logs = log_parser.get_request_logs()
    
    print(f"Parsed logs: {len(apm_logs)} APM, {len(application_logs)} Application, {len(request_logs)} Request")
    
    # Aggregate logs
    apm_aggregator = APMAggregator()
    apm_result = apm_aggregator.aggregate(apm_logs)
    
    application_aggregator = ApplicationAggregator()
    application_result = application_aggregator.aggregate(application_logs)
    
    request_aggregator = RequestAggregator()
    request_result = request_aggregator.aggregate(request_logs)
    
    # Write output files
    write_json_output('apm.json', apm_result)
    write_json_output('application.json', application_result)
    write_json_output('request.json', request_result)
    
    print("✓ Successfully generated output files:")
    print("  - apm.json")
    print("  - application.json")
    print("  - request.json")


def write_json_output(filename: str, data: Dict[str, Any]):
    """Write aggregated data to JSON file"""
    try:
        with open(filename, 'w', encoding='utf-8') as f:
            json.dump(data, f, indent=4)
    except Exception as e:
        print(f"Error writing {filename}: {e}", file=sys.stderr)
        sys.exit(1)


if __name__ == '__main__':
    main()

