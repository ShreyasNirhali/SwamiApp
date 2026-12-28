import re

with open('app/src/main/java/com/example/data/AartiData.kt', 'r') as f:
    content = f.read()

content = content.replace('"श्री स्वामी समर्थ तारक मंत्र"', '"१. श्री स्वामी समर्थ तारक मंत्र"')
content = content.replace('"श्री स्वामी समर्थ आरती (दिंडोरी प्रणित)"', '"२. श्री स्वामी समर्थ आरती (दिंडोरी प्रणित)"')
content = content.replace('"श्री स्वामी समर्थ महाराजांची आरती"', '"३. श्री स्वामी समर्थ महाराजांची आरती"')
content = content.replace('"श्री स्वामी समर्थ महाराजांची प्रार्थना"', '"४. श्री स्वामी समर्थ महाराजांची प्रार्थना"')
content = content.replace('"श्री स्वामी समर्थ काकड आरती"', '"५. श्री स्वामी समर्थ काकड आरती"')
content = content.replace('"काल भैरव अष्टक"', '"६. काल भैरव अष्टक"')

with open('app/src/main/java/com/example/data/AartiData.kt', 'w') as f:
    f.write(content)

