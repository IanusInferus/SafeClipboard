package org.safeclipboard;

import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class PendingShareTest {
    @After public void reset() { PendingShare.clear(); }
    @Test public void newShareReplacesOldShare() {
        PendingShare.replace("first");
        PendingShare.replace("second");
        assertEquals("second", PendingShare.take());
    }
    @Test public void pasteConsumesTextExactlyOnce() {
        PendingShare.replace("text");
        assertTrue(PendingShare.hasText());
        assertEquals("text", PendingShare.take());
        assertFalse(PendingShare.hasText());
        assertNull(PendingShare.take());
    }
    @Test public void cancelClearsText() {
        PendingShare.replace("text");
        PendingShare.clear();
        assertFalse(PendingShare.hasText());
        assertNull(PendingShare.take());
    }
}
