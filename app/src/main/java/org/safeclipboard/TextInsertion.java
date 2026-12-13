package org.safeclipboard;

final class TextInsertion {
    record Result(String text, int cursor) {}

    static Result insert(String original, int start, int end, String addition) {
        // Some editors do not expose selection. Append in that case.
        if (start < 0 || end < 0) start = end = original.length();
        int low = Math.min(original.length(), Math.min(start, end));
        int high = Math.min(original.length(), Math.max(start, end));
        return new Result(original.substring(0, low) + addition + original.substring(high),
                low + addition.length());
    }
}
