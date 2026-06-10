from datetime import datetime, timezone, timedelta
import math

# "2026-06-10T13:41:24.430Z"
date_str = "2026-06-10T13:41:24.430Z".replace("Z", "+0000")
accept_dt = datetime.strptime(date_str, "%Y-%m-%dT%H:%M:%S.%f%z")
accept_ms = int(accept_dt.timestamp() * 1000)

current_time_str = "2026-06-10T08:11:24.000Z".replace("Z", "+0000")
current_time_dt = datetime.strptime(current_time_str, "%Y-%m-%dT%H:%M:%S.%f%z")
current_time = int(current_time_dt.timestamp() * 1000)

corrected_accept_ms = accept_ms

if corrected_accept_ms > current_time + 60_000:
    raw_offset = corrected_accept_ms - current_time
    device_offset = 19800000
    
    print(f"rawOffset: {raw_offset}, deviceOffset: {device_offset}")
    
    if abs(raw_offset - device_offset) < 3600000:
        corrected_accept_ms -= device_offset
        print("Applied deviceOffset correction")
    elif abs(raw_offset - 19800000) < 3600000:
        corrected_accept_ms -= 19800000
        print("Applied IST fallback correction")
    elif abs(raw_offset - 10800000) < 3600000:
        corrected_accept_ms -= 10800000
        print("Applied AST fallback correction")

threshold_minutes = 3
deadline_millis = corrected_accept_ms + (threshold_minutes * 60000)

diff = deadline_millis - current_time
secs = int(diff / 1000)
print(f"Timer text: {secs // 60:02d}:{secs % 60:02d}")
