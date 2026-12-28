import re

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'r') as f:
    content = f.read()

# Replace \"\"\" with """
content = content.replace('\\"\\"\\"', '"""')

# Replace KeyboardArrowUp and KeyboardArrowDown with proper imports
content = content.replace('androidx.compose.material.icons.Icons.Default.KeyboardArrowUp', 'androidx.compose.material.icons.filled.KeyboardArrowUp')
content = content.replace('androidx.compose.material.icons.Icons.Default.KeyboardArrowDown', 'androidx.compose.material.icons.filled.KeyboardArrowDown')

# Add imports for KeyboardArrowUp and KeyboardArrowDown
if 'import androidx.compose.material.icons.filled.KeyboardArrowUp' not in content:
    content = content.replace('import androidx.compose.material.icons.filled.ArrowBack', 'import androidx.compose.material.icons.filled.ArrowBack\nimport androidx.compose.material.icons.filled.KeyboardArrowUp\nimport androidx.compose.material.icons.filled.KeyboardArrowDown')

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'w') as f:
    f.write(content)

