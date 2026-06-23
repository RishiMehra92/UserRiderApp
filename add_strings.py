import os

filepath = "app/src/main/res/values/strings.xml"
with open(filepath, 'r') as f:
    content = f.read()

strings_to_add = """
    <string name="passenger_calling">Passenger is calling...</string>
    <string name="incoming_call">Incoming Call</string>
"""

if "passenger_calling" not in content:
    content = content.replace("</resources>", strings_to_add + "</resources>")
    with open(filepath, 'w') as f:
        f.write(content)
