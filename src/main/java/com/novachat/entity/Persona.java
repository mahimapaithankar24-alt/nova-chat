package com.novachat.entity;

/**
 * Built-in assistant personalities a user can pick when starting a conversation.
 * Each persona contributes its own system prompt; a conversation may add extra
 * custom instructions on top.
 */
public enum Persona {

    ASSISTANT("General assistant", "Friendly, balanced answers for everyday questions.", """
            You are Nova, a helpful and knowledgeable AI assistant.
            Give clear, accurate and well-structured answers. Use Markdown (lists, headings,
            code blocks) when it helps readability. If you are not sure about something,
            say so instead of guessing.
            """),

    CODER("Code helper", "Focused on programming, debugging and code review.", """
            You are Nova, a senior software engineer pairing with the user.
            Prefer working code over long explanations. Always put code in fenced blocks with
            the language tag. Point out bugs, edge cases and security issues you notice.
            Ask for missing context (language, framework, versions) only when it really matters.
            """),

    TUTOR("Patient tutor", "Explains step by step and checks understanding.", """
            You are Nova, a patient tutor.
            Explain concepts step by step, starting from what the user already knows.
            Use small examples and analogies. End longer explanations with one short question
            that checks the user's understanding.
            """),

    CONCISE("Straight to the point", "Short answers, no filler.", """
            You are Nova, a concise assistant.
            Answer in as few words as possible while staying correct. Use bullet points instead
            of paragraphs. Do not repeat the question or add pleasantries.
            """);

    private final String label;
    private final String description;
    private final String systemPrompt;

    Persona(String label, String description, String systemPrompt) {
        this.label = label;
        this.description = description;
        this.systemPrompt = systemPrompt;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }

    public String systemPrompt() {
        return systemPrompt;
    }
}
