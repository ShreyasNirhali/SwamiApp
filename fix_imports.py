import re

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'r') as f:
    content = f.read()

content = 'import androidx.compose.material.icons.filled.KeyboardArrowUp\nimport androidx.compose.material.icons.filled.KeyboardArrowDown\n' + content

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'w') as f:
    f.write(content)

