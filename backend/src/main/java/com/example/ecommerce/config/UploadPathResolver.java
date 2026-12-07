package com.example.ecommerce.config;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class UploadPathResolver {
    public Path resolve() {
        Path workingDirectory = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path localUploads = workingDirectory.resolve("uploads");
        Path parentUploads = workingDirectory.getParent() == null
                ? null
                : workingDirectory.getParent().resolve("uploads");

        if (parentUploads != null && Files.isDirectory(parentUploads)) return parentUploads;
        return localUploads;
    }
}
