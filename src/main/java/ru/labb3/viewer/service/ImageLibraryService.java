package ru.labb3.viewer.service;

import ru.labb3.viewer.model.ImageCollection;
import ru.labb3.viewer.model.ImageEntry;
import ru.labb3.viewer.model.ImageFilter;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ImageLibraryService {

    public ImageCollection load(Path folder, ImageFilter filter) throws IOException {
        List<ImageEntry> entries = new ArrayList<ImageEntry>();

        if (folder == null || !Files.exists(folder) || !Files.isDirectory(folder)) {
            return new ImageCollection(entries);
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder)) {
            for (Path path : stream) {
                if (!Files.isRegularFile(path) || !isSupportedImage(path, filter)) {
                    continue;
                }
                BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class);
                entries.add(new ImageEntry(
                        path,
                        attributes.size(),
                        attributes.lastModifiedTime(),
                        buildDetails(path, attributes.lastModifiedTime(), attributes.size())
                ));
            }
        }

        entries.sort(new Comparator<ImageEntry>() {
            @Override
            public int compare(ImageEntry left, ImageEntry right) {
                return left.getPath().getFileName().toString()
                        .compareToIgnoreCase(right.getPath().getFileName().toString());
            }
        });

        return new ImageCollection(entries);
    }

    private boolean isSupportedImage(Path path, ImageFilter filter) {
        String fileName = path.getFileName().toString();
        boolean anySupported = fileName.toLowerCase().endsWith(".jpg")
                || fileName.toLowerCase().endsWith(".jpeg")
                || fileName.toLowerCase().endsWith(".png")
                || fileName.toLowerCase().endsWith(".gif");
        return anySupported && filter.matches(fileName);
    }

    private String buildDetails(Path path, FileTime modifiedTime, long size) {
        String extension = extractExtension(path);
        SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        StringBuilder builder = new StringBuilder();
        builder.append("Файл: ").append(path.getFileName()).append('\n');
        builder.append("Путь: ").append(path.toAbsolutePath()).append('\n');
        builder.append("Тип: ").append(extension.isEmpty() ? "без расширения" : extension.toUpperCase()).append('\n');
        builder.append("Размер: ").append(formatSize(size)).append('\n');
        builder.append("Изменён: ").append(format.format(new Date(modifiedTime.toMillis()))).append('\n');
        builder.append(ExifHelper.readExif(path));
        return builder.toString();
    }

    private String extractExtension(Path path) {
        String fileName = path.getFileName().toString();
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot + 1) : "";
    }

    private String formatSize(long size) {
        if (size < 1024) {
            return size + " байт";
        }
        double kilobytes = size / 1024.0;
        if (kilobytes < 1024) {
            return new DecimalFormat("0.0").format(kilobytes) + " КБ";
        }
        return new DecimalFormat("0.0").format(kilobytes / 1024.0) + " МБ";
    }
}
