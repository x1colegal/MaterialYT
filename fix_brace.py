with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    lines = f.readlines()

# The extra brace is after `error = e.message ?: "Failed to load video streams"`
# Let's find it
for i in range(1560, 1580):
    if "Failed to load video streams" in lines[i]:
        if lines[i+1].strip() == "}":
            if lines[i+2].strip() == "}":
                lines[i+2] = "" # Remove extra brace
                break

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.writelines(lines)
