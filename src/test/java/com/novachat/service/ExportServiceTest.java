package com.novachat.service;

import com.novachat.entity.Conversation;
import com.novachat.entity.Message;
import com.novachat.entity.Persona;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExportServiceTest {

    @Test
    void rendersTranscriptInOrder() {
        Conversation c = Conversation.builder().title("Spring tips").persona(Persona.CODER).build();
        Instant t = Instant.parse("2026-11-26T05:00:00Z");
        List<Message> messages = List.of(
                Message.builder().role(Message.Role.USER).content("What is a bean?").createdAt(t).build(),
                Message.builder().role(Message.Role.ASSISTANT).content("An object Spring manages.").createdAt(t).build());

        String md = ExportService.render(c, messages);

        assertThat(md).startsWith("# Spring tips\n");
        assertThat(md).contains("Persona: Code helper");
        assertThat(md.indexOf("**You**")).isLessThan(md.indexOf("**Nova**"));
        assertThat(md).contains("2026-11-26 05:00 UTC");
    }

    @Test
    void fileNameIsSlugified() {
        Conversation c = Conversation.builder().title("How do I: deploy?!").build();
        assertThat(ExportService.fileNameFor(c)).isEqualTo("how-do-i-deploy.md");
    }
}
