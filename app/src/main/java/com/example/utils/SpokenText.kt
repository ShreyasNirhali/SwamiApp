package com.example.utils

private const val PAUSE = "[।॥|!]"

/** A run of pause marks, with the verse number or the refrain sign (धृ) that may stand inside it. */
private val pauseMarks = Regex("""\s*$PAUSE(?:\s|$PAUSE)*(?:(?:[०-९0-9]+|धृ\s*[०.]?)\s*$PAUSE(?:\s|$PAUSE)*)?""")
private val visarga = Regex("""(?<=\p{InDevanagari}):(?=\p{InDevanagari}|\s*(?:$PAUSE|$))""")
private val repeatedPauses = Regex("""[\s,]*,[\s,]*""")

/**
 * [text] as it should be read out: the marks between the parts of a verse become short pauses,
 * and verse numbers are left out. What the reader sees on the screen does not change.
 */
fun spokenText(text: String): String = text
    .replace(visarga, "ः")
    .replace(pauseMarks, ", ")
    .replace("द़", "द") // the dot only keeps द् from joining the next letter on the screen
    .replace("्-", "्")
    .replace(Regex("[-•\"“”‘’]"), " ")
    .replace(Regex("""\.{2,}"""), ",")
    .replace(Regex("""\s*\n\s*"""), ", ")
    .replace(repeatedPauses, ", ")
    .replace(Regex("""([.?]),"""), "$1")
    .replace(Regex(" +"), " ")
    .trim(' ', ',')

/** Splits a text at its blank lines. */
fun paragraphs(text: String): List<String> =
    text.split(Regex("""\n\s*\n""")).map { it.trim() }.filter { it.isNotEmpty() }
