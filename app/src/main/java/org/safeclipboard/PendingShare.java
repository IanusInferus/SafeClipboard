package org.safeclipboard;

/** Process memory only: never writes shared content to disk or the clipboard. */
final class PendingShare {
    private static String text;

    static void replace(CharSequence value) { text = value == null ? null : value.toString(); }
    static boolean hasText() { return text != null && !text.isEmpty(); }
    static String take() {
        String value = text;
        text = null;
        return value;
    }
    static void clear() { text = null; }
}
