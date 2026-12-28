import re

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'r') as f:
    content = f.read()

# Fix the import package issue
if content.startswith('import androidx.compose.material.icons.filled.KeyboardArrowUp'):
    content = content.replace('import androidx.compose.material.icons.filled.KeyboardArrowUp\nimport androidx.compose.material.icons.filled.KeyboardArrowDown\npackage com.example.ui.screens', 'package com.example.ui.screens\nimport androidx.compose.material.icons.filled.KeyboardArrowUp\nimport androidx.compose.material.icons.filled.KeyboardArrowDown')

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'w') as f:
    f.write(content)

