package com.catchdoll.server.controller;

import com.catchdoll.server.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 50L * 1024 * 1024;
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "mov", "avi", "m4v");
    private static final Set<String> IMAGE_CONTENT_TYPES = Set.of(
        "image/jpeg",
        "image/png",
        "image/gif",
        "image/webp"
    );
    private static final Set<String> VIDEO_CONTENT_TYPES = Set.of(
        "video/mp4",
        "video/quicktime",
        "video/x-msvideo",
        "video/x-m4v"
    );

    private final Path uploadRoot;

    public FileController(@Value("${file.upload-dir:uploads}") String uploadDir) {
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.success(save(file, "image", IMAGE_EXTENSIONS, IMAGE_CONTENT_TYPES, MAX_IMAGE_SIZE));
    }

    @PostMapping("/upload/video")
    public Result<Map<String, Object>> uploadVideo(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.success(save(file, "video", VIDEO_EXTENSIONS, VIDEO_CONTENT_TYPES, MAX_VIDEO_SIZE));
    }

    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam String url) throws IOException {
        if (url == null || !url.startsWith("/uploads/")) {
            return Result.error("文件路径不合法");
        }
        Path target = uploadRoot.resolve(url.substring("/uploads/".length())).normalize();
        if (!target.startsWith(uploadRoot)) {
            return Result.error("文件路径不合法");
        }
        Files.deleteIfExists(target);
        return Result.success();
    }

    private Map<String, Object> save(
        MultipartFile file,
        String type,
        Set<String> allowedExtensions,
        Set<String> allowedContentTypes,
        long maxSize
    ) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超过限制");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = extensionOf(originalName);
        if (!allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException("不支持的文件类型");
        }

        String contentType = normalizeContentType(file.getContentType());
        if (!allowedContentTypes.contains(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型");
        }

        String day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Path dir = uploadRoot.resolve(type).resolve(day).normalize();
        Files.createDirectories(dir);

        String filename = UUID.randomUUID() + "." + extension;
        Path target = dir.resolve(filename).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("文件路径不合法");
        }
        file.transferTo(target);

        String url = "/uploads/" + type + "/" + day + "/" + filename;
        return Map.of(
            "url", url,
            "originalName", originalName,
            "size", file.getSize(),
            "contentType", contentType
        );
    }

    private String extensionOf(String filename) {
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null) {
            return "";
        }
        return contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
    }
}
