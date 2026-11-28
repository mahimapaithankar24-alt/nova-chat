package com.novachat.service;

import com.novachat.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentValidationTest {

    @Test
    void acceptsSupportedExtensionRegardlessOfReportedContentType() {
        var file = new MockMultipartFile("file", "notes.MD", "application/octet-stream", "# hi".getBytes());
        assertThatCode(() -> DocumentService.validate(file, "notes.MD")).doesNotThrowAnyException();
    }

    @Test
    void rejectsUnsupportedAndEmptyFiles() {
        var exe = new MockMultipartFile("file", "run.exe", "application/octet-stream", new byte[]{1});
        assertThatThrownBy(() -> DocumentService.validate(exe, "run.exe")).isInstanceOf(ApiException.class);

        var empty = new MockMultipartFile("file", "a.txt", "text/plain", new byte[0]);
        assertThatThrownBy(() -> DocumentService.validate(empty, "a.txt")).isInstanceOf(ApiException.class);
    }
}
