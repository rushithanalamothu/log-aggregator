"""
APM Aggregator - Aggregates Application Performance Metrics
"""
from typing import Dict, List, Any
import statistics


class APMAggregator:
    """Aggregator for APM (Application Performance Metrics) logs"""
    
    def aggregate(self, logs: List[Dict[str, Any]]) -> Dict[str, Any]:
        """
        Aggregate APM logs by metric type
        Calculates minimum, median, average, and maximum for each metric
        """
        if not logs:
            return {}
        
        # Group values by metric type
        metrics_data: Dict[str, List[float]] = {}
        
        for log in logs:
            metric = log.get('metric')
            value = log.get('value')
            
            if metric and value is not None:
                if metric not in metrics_data:
                    metrics_data[metric] = []
                metrics_data[metric].append(float(value))
        
        # Calculate aggregations for each metric
        result = {}
        for metric, values in sorted(metrics_data.items()):
            if values:
                result[metric] = {
                    'minimum': min(values),
                    'median': statistics.median(values),
                    'average': statistics.mean(values),
                    'max': max(values)
                }
        
        return result

