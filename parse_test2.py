from datetime import datetime
date_str = "2026-06-10T14:00:59.000Z".replace("Z", "+0000")
dt = datetime.strptime(date_str, "%Y-%m-%dT%H:%M:%S.%f%z")
print("Parsed Unix MS:", int(dt.timestamp() * 1000))
