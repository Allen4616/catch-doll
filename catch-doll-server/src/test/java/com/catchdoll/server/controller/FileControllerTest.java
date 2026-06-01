package com.catchdoll.server.controller;

import com.catchdoll.server.common.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileControllerTest {

    @TempDir
    private Path tempDir;

    @Test
    void uploadImageRejectsFilesLargerThanFiveMegabytes() {
        FileController controller = new FileController(tempDir.toString());
        byte[] content = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "large.png", "image/png", content);

        assertThatThrownBy(() -> controller.uploadImage(file))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("文件大小");
    }

    @Test
    void uploadImageRejectsNonImageContentTypeEvenWhenExtensionLooksValid() {
        FileController controller = new FileController(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile("file", "shell.jpg", "application/x-msdownload", new byte[] {1, 2, 3});

        assertThatThrownBy(() -> controller.uploadImage(file))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("文件类型");
    }

    @Test
    void uploadImageStoresAllowedImageUnderUploadRoot() throws Exception {
        FileController controller = new FileController(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile("file", "cover.png", "image/png", new byte[] {1, 2, 3});

        Result<Map<String, Object>> result = controller.uploadImage(file);

        assertThat(result.getCode()).isEqualTo(200);
        String url = String.valueOf(result.getData().get("url"));
        assertThat(url).startsWith("/uploads/image/");
        Path stored = tempDir.resolve(url.substring("/uploads/".length())).normalize();
        assertThat(stored.toString()).startsWith(tempDir.toAbsolutePath().normalize().toString());
        assertThat(Files.exists(stored)).isTrue();
    }

    @Test
    void deleteRejectsPathTraversalOutsideUploadRoot() throws Exception {
        FileController controller = new FileController(tempDir.toString());

        Result<?> result = controller.delete("/uploads/../application.yml");

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMessage()).isEqualTo("文件路径不合法");
    }
}
