package org.safeclipboard;

import org.junit.Test;
import static org.junit.Assert.*;

public class TextInsertionTest {
    @Test public void insertsAtCursorWithoutReplacingExistingText() {
        TextInsertion.Result result = TextInsertion.insert("hello world", 6, 6, "new ");
        assertEquals("hello new world", result.text());
        assertEquals(10, result.cursor());
    }
    @Test public void replacesSelectionInEitherDirection() {
        assertEquals("hello Android", TextInsertion.insert("hello world", 11, 6, "Android").text());
    }
    @Test public void appendsWhenSelectionUnavailable() {
        assertEquals("existing追加\n", TextInsertion.insert("existing", -1, -1, "追加\n").text());
    }
    @Test public void preservesUnicodeAndUsesUtf16CursorOffsets() {
        TextInsertion.Result result = TextInsertion.insert("A😀B", 1, 3, "世界");
        assertEquals("A世界B", result.text());
        assertEquals(3, result.cursor());
    }
    @Test public void boundsStaleSelection() {
        assertEquals("abc!", TextInsertion.insert("abc", 10, 20, "!").text());
    }
}
