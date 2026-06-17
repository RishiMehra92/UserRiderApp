import os

files_to_check = [
    "app/src/main/java/com/inride/client/presentation/home/HomeActivity.kt",
    "app/src/main/java/com/inride/client/presentation/arriving/viewmodel/ArrivingDriverViewModel.kt",
    "app/src/main/java/com/inride/client/presentation/home/helper/ApiHelper.kt",
    "app/src/main/java/com/inride/client/core/fcm/GCMIntentService.kt"
]

tags_to_remove = ["REALLOC_MAP_ANIMATION", "ETA_FLOW", "DRIVER_CANCEL_FLOW"]

for filepath in files_to_check:
    if not os.path.exists(filepath): continue
    with open(filepath, "r") as f:
        content = f.read()

    new_content = []
    i = 0
    length = len(content)
    while i < length:
        # Look for Log start
        if content.startswith("android.util.Log.", i) or content.startswith("Log.d", i) or content.startswith("logger.", i) or content.startswith("logger(", i):
            start_idx = i
            # Find the opening parenthesis
            paren_idx = content.find("(", i)
            if paren_idx != -1 and paren_idx - i < 30: # reasonable distance
                paren_count = 1
                j = paren_idx + 1
                while j < length and paren_count > 0:
                    if content[j] == "(": paren_count += 1
                    elif content[j] == ")": paren_count -= 1
                    j += 1
                
                log_statement = content[start_idx:j]
                
                # Check if it contains any of the tags
                if any(tag in log_statement for tag in tags_to_remove):
                    # Skip adding this statement
                    # Also skip trailing spaces and one newline
                    while j < length and content[j] in [' ', '\t']:
                        j += 1
                    if j < length and content[j] == '\n':
                        j += 1
                    i = j
                    continue

        new_content.append(content[i])
        i += 1

    with open(filepath, "w") as f:
        f.write("".join(new_content))

print("Logs removed successfully.")
