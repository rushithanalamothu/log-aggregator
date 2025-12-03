"""
Request Aggregator - Aggregates Request logs by API route
"""
from typing import Dict, List, Any
import statistics


class RequestAggregator:
    """Aggregator for Request logs"""
    
    def aggregate(self, logs: List[Dict[str, Any]]) -> Dict[str, Any]:
        """
        Aggregate Request logs by API route
        Calculates response time statistics and status code counts per route
        """
        if not logs:
            return {}
        
        # Group data by request URL (API route)
        routes_data: Dict[str, Dict[str, Any]] = {}
        
        for log in logs:
            url = log.get('request_url')
            response_time = log.get('response_time_ms')
            status_code = log.get('response_status')
            
            if url and response_time is not None and status_code is not None:
                if url not in routes_data:
                    routes_data[url] = {
                        'response_times': [],
                        'status_codes': []
                    }
                
                routes_data[url]['response_times'].append(float(response_time))
                routes_data[url]['status_codes'].append(int(status_code))
        
        # Calculate aggregations for each route
        result = {}
        for url in sorted(routes_data.keys()):
            data = routes_data[url]
            response_times = sorted(data['response_times'])
            
            result[url] = {
                'response_times': self._calculate_response_time_stats(response_times),
                'status_codes': self._count_status_codes(data['status_codes'])
            }
        
        return result
    
    def _calculate_response_time_stats(self, response_times: List[float]) -> Dict[str, float]:
        """Calculate min, max, and percentiles for response times"""
        if not response_times:
            return {}
        
        return {
            'min': min(response_times),
            '50_percentile': self._percentile(response_times, 50),
            '90_percentile': self._percentile(response_times, 90),
            '95_percentile': self._percentile(response_times, 95),
            '99_percentile': self._percentile(response_times, 99),
            'max': max(response_times)
        }
    
    def _percentile(self, sorted_values: List[float], percentile: float) -> float:
        """Calculate the percentile of a sorted list of values"""
        if not sorted_values:
            return 0.0
        
        # Using nearest-rank method
        index = (percentile / 100.0) * len(sorted_values)
        
        if index.is_integer():
            return sorted_values[int(index) - 1]
        else:
            return sorted_values[int(index)]
    
    def _count_status_codes(self, status_codes: List[int]) -> Dict[str, int]:
        """Count status codes by category (2XX, 4XX, 5XX, etc.)"""
        counts = {
            '2XX': 0,
            '4XX': 0,
            '5XX': 0
        }
        
        for code in status_codes:
            if 200 <= code < 300:
                counts['2XX'] += 1
            elif 400 <= code < 500:
                counts['4XX'] += 1
            elif 500 <= code < 600:
                counts['5XX'] += 1
            # We could add more categories (1XX, 3XX) if needed
        
        return counts

