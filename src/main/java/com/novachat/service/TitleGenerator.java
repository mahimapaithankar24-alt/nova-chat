package com.novachat.service;

/**
 * Builds a conversation title from the first user message, so chats don't all stay "New chat".
 * Deliberately local (no extra model call), which keeps it free and instant.
 */
public final class TitleGenerator {

    static final int MAX_LENGTH = 48;

    private TitleGenerator() {
    }

    public static String fromFirstMessage(String message) {
        if (message == null) {
            return null;
        }
        String text = message
                .replaceAll("```[\\s\\S]*?(```|$)", " ")   // drop code blocks
                .replaceAll("[#>*_`\\[\\]]", " ")            // drop markdown symbols
                .replaceAll("\\s+", " ")
                .trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > MAX_LENGTH) {
            int cut = text.lastIndexOf(' ', MAX_LENGTH);
            text = text.substring(0, cut > MAX_LENGTH / 2 ? cut : MAX_LENGTH).trim() + "…";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
