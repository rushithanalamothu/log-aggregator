"""
Application Aggregator - Aggregates Application logs by severity level
"""
from typing import Dict, List, Any


class ApplicationAggregator:
    """Aggregator for Application logs"""
    
    def aggregate(self, logs: List[Dict[str, Any]]) -> Dict[str, int]:
        """
        Aggregate Application logs by severity level
        Returns count of logs by level (ERROR, WARNING, INFO, DEBUG, etc.)
        """
        if not logs:
            return {}
        
        # Count logs by severity level
        level_counts: Dict[str, int] = {}
        
        for log in logs:
            level = log.get('level')
            if level:
                level = str(level).upper()
                level_counts[level] = level_counts.get(level, 0) + 1
        
        # Sort by level name for consistent output
        return dict(sorted(level_counts.items()))

