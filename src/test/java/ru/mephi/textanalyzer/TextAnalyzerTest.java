package ru.mephi.textanalyzer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TextAnalyzerTest {

    @Test
    void countsWordsAndCharacters() {
        var result = TextAnalyzer.analyze("Hello world");

        assertEquals(11, result.characters());
        assertEquals(2, result.words());
        assertEquals(1, result.lines());
    }

    @Test
    void handlesEmptyText() {
        var result = TextAnalyzer.analyze("");

        assertEquals(0, result.characters());
        assertEquals(0, result.words());
        assertEquals(0, result.lines());
    }

    @Test
    void countsMultipleLines() {
        var result = TextAnalyzer.analyze("one\ntwo");

        assertEquals(7, result.characters());
        assertEquals(2, result.words());
        assertEquals(2, result.lines());
    }
}
