from datetime import datetime
date_str = "2026-06-10T05:43:39.430Z".replace("Z", "+0000")
dt = datetime.strptime(date_str, "%Y-%m-%dT%H:%M:%S.%f%z")
print(int(dt.timestamp() * 1000))
