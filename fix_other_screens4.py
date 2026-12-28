import re

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'r') as f:
    content = f.read()

# Fix types in ExpandableQuestionCard
content = content.replace('fontSize: Int,', 'fontSize: Float,')

# Fix Icons
content = content.replace('androidx.compose.material.icons.filled.KeyboardArrowUp', 'androidx.compose.material.icons.Icons.Default.KeyboardArrowUp')
content = content.replace('androidx.compose.material.icons.filled.KeyboardArrowDown', 'androidx.compose.material.icons.Icons.Default.KeyboardArrowDown')

# If they were never replaced from my last script:
if 'import androidx.compose.material.icons.filled.KeyboardArrowUp' not in content:
    content = content.replace('import androidx.compose.material.icons.filled.ArrowBack', 'import androidx.compose.material.icons.filled.ArrowBack\nimport androidx.compose.material.icons.filled.KeyboardArrowUp\nimport androidx.compose.material.icons.filled.KeyboardArrowDown')

# Replace the usage with direct Icons.Default.KeyboardArrowUp if we imported it
content = content.replace('androidx.compose.material.icons.Icons.Default.KeyboardArrowUp', 'Icons.Default.KeyboardArrowUp')
content = content.replace('androidx.compose.material.icons.Icons.Default.KeyboardArrowDown', 'Icons.Default.KeyboardArrowDown')


with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'w') as f:
    f.write(content)

