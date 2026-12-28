import re

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'r') as f:
    content = f.read()

# Fix the first ExpandableQuestionCard
content = content.replace('answer = "अक्कलकोटचे', 'answer = """अक्कलकोटचे')
content = content.replace('येथे त्यांनी जगातील अनेकांना मार्गदर्शन केले.",', 'येथे त्यांनी जगातील अनेकांना मार्गदर्शन केले.""",')

# Fix the second ExpandableQuestionCard
content = content.replace('answer = "इसवी सन', 'answer = """इसवी सन')
content = content.replace('आपल्याला मार्ग दाखवीत आहे.",', 'आपल्याला मार्ग दाखवीत आहे.""",')

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'w') as f:
    f.write(content)

