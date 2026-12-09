import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

# Fix modifier
content = content.replace("modifier = androidx.compose.ui.Modifier.size(1.dp).alpha(0f)", "modifier = androidx.compose.ui.Modifier.androidx.compose.foundation.layout.size(androidx.compose.ui.unit.dp(1f)).androidx.compose.ui.draw.alpha(0f)")
# Actually that syntax is wrong. I'll just use imports.

imports = """import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.size
"""

content = content.replace("import android.os.Bundle", imports + "import android.os.Bundle")

content = content.replace("modifier = androidx.compose.ui.Modifier.androidx.compose.foundation.layout.size(androidx.compose.ui.unit.dp(1f)).androidx.compose.ui.draw.alpha(0f)", "modifier = androidx.compose.ui.Modifier.size(1.dp).alpha(0f)")
content = content.replace("modifier = androidx.compose.ui.Modifier.size(androidx.compose.ui.unit.dp(1f)).alpha(0f)", "modifier = androidx.compose.ui.Modifier.size(1.dp).alpha(0f)")

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
