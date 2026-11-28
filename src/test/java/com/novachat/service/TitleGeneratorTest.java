package com.novachat.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TitleGeneratorTest {

    @Test
    void shortMessageBecomesTitleWithCapitalLetter() {
        assertThat(TitleGenerator.fromFirstMessage("how do I reverse a list in python?"))
                .isEqualTo("How do I reverse a list in python?");
    }

    @Test
    void longMessageIsCutAtWordBoundary() {
        String title = TitleGenerator.fromFirstMessage(
                "Can you explain the difference between optimistic and pessimistic locking in databases");
        assertThat(title).endsWith("…");
        assertThat(title.length()).isLessThanOrEqualTo(TitleGenerator.MAX_LENGTH + 1);
        assertThat(title).doesNotContain("  ");
    }

    @Test
    void codeBlocksAndMarkdownAreIgnored() {
        assertThat(TitleGenerator.fromFirstMessage("## Fix this\n```java\nint x = 1;\n```"))
                .isEqualTo("Fix this");
    }

    @Test
    void blankGivesNull() {
        assertThat(TitleGenerator.fromFirstMessage("```\n```")).isNull();
        assertThat(TitleGenerator.fromFirstMessage(null)).isNull();
    }
}
