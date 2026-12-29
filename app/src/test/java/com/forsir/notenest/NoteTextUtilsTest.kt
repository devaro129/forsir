package com.forsir.notenest
import com.forsir.notenest.util.NoteTextUtils
import org.junit.Assert.assertEquals
import org.junit.Test
class NoteTextUtilsTest {
 @Test fun countsWordsAndCharacters(){assertEquals(3,NoteTextUtils.wordCount("one two three"));assertEquals(13,NoteTextUtils.characterCount("one two three"))}
 @Test fun readingTimeRoundsUp(){assertEquals(0,NoteTextUtils.readingMinutes(""));assertEquals(1,NoteTextUtils.readingMinutes("short note"));assertEquals(2,NoteTextUtils.readingMinutes((1..201).joinToString(" "){"word"}))}
 @Test fun suggestsCategoryColors(){assertEquals(0xFFE3ECF8.toInt(),NoteTextUtils.suggestedColor("Study"))}
}