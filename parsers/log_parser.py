"""
Log Parser - Classifies log entries into different types
"""
from typing import Dict, List, Any
import re


class LogParser:
    """Parser that classifies log entries into APM, Application, and Request logs"""
    
    def __init__(self):
        self.apm_logs: List[Dict[str, Any]] = []
        self.application_logs: List[Dict[str, Any]] = []
        self.request_logs: List[Dict[str, Any]] = []
        self.invalid_logs: List[tuple] = []  # (line_num, line) for debugging
    
    def parse_line(self, line: str, line_num: int) -> None:
        """Parse a single log line and classify it"""
        try:
            # Parse key-value pairs from the log line
            log_entry = self._parse_key_value_pairs(line)
            
            if not log_entry:
                self.invalid_logs.append((line_num, line))
                return
            
            # Classify the log entry
            log_type = self._classify_log(log_entry)
            
            if log_type == 'apm':
                self.apm_logs.append(log_entry)
            elif log_type == 'application':
                self.application_logs.append(log_entry)
            elif log_type == 'request':
                self.request_logs.append(log_entry)
            else:
                self.invalid_logs.append((line_num, line))
        
        except Exception:
            # If parsing fails, treat as invalid log
            self.invalid_logs.append((line_num, line))
    
    def _parse_key_value_pairs(self, line: str) -> Dict[str, Any]:
        """Parse key=value pairs from a log line"""
        log_entry = {}
        
        # Pattern to match key=value pairs, handling quoted values
        pattern = r'(\w+)=("(?:[^"\\]|\\.)*"|[^\s]+)'
        matches = re.findall(pattern, line)
        
        for key, value in matches:
            # Remove quotes if present
            if value.startswith('"') and value.endswith('"'):
                value = value[1:-1]
            
            # Try to convert to appropriate type
            try:
                # Try integer
                value = int(value)
            except ValueError:
                try:
                    # Try float
                    value = float(value)
                except ValueError:
                    # Keep as string
                    pass
            
            log_entry[key] = value
        
        return log_entry
    
    def _classify_log(self, log_entry: Dict[str, Any]) -> str:
        """Classify a log entry based on its keys"""
        keys = set(log_entry.keys())
        
        # APM logs have 'metric' and 'value' keys
        if 'metric' in keys and 'value' in keys:
            return 'apm'
        
        # Application logs have 'level' key
        if 'level' in keys:
            return 'application'
        
        # Request logs have request_method, request_url, response_status, response_time_ms
        if all(k in keys for k in ['request_method', 'request_url', 'response_status', 'response_time_ms']):
            return 'request'
        
        return 'unknown'
    
    def get_apm_logs(self) -> List[Dict[str, Any]]:
        """Get all APM logs"""
        return self.apm_logs
    
    def get_application_logs(self) -> List[Dict[str, Any]]:
        """Get all Application logs"""
        return self.application_logs
    
    def get_request_logs(self) -> List[Dict[str, Any]]:
        """Get all Request logs"""
        return self.request_logs
    
    def get_invalid_logs(self) -> List[tuple]:
        """Get all invalid/unparseable logs"""
        return self.invalid_logs

