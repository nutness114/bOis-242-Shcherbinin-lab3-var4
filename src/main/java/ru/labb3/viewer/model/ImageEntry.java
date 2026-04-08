package ru.labb3.viewer.model;

import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

public class ImageEntry {
    private final Path path;
    private final long size;
    private final FileTime modifiedTime;
    private final String details;

    public ImageEntry(Path path, long size, FileTime modifiedTime, String details) {
        this.path = path;
        this.size = size;
        this.modifiedTime = modifiedTime;
        this.details = details;
    }

    public Path getPath() {
        return path;
    }

    public long getSize() {
        return size;
    }

    public FileTime getModifiedTime() {
        return modifiedTime;
    }

    public String getDetails() {
        return details;
    }
}
