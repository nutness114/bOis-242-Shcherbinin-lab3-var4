package ru.labb3.viewer.service;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ExifHelper {
    private ExifHelper() {
    }

    public static String readExif(Path path) {
        try {
            Class<?> imageMetadataReaderClass = Class.forName("com.drew.imaging.ImageMetadataReader");
            Class<?> metadataClass = Class.forName("com.drew.metadata.Metadata");
            Class<?> directoryClass = Class.forName("com.drew.metadata.Directory");
            Class<?> tagClass = Class.forName("com.drew.metadata.Tag");

            Method readMetadata = imageMetadataReaderClass.getMethod("readMetadata", File.class);
            Method getDirectories = metadataClass.getMethod("getDirectories");
            Method getTags = directoryClass.getMethod("getTags");
            Method getTagName = tagClass.getMethod("getTagName");
            Method getDescription = tagClass.getMethod("getDescription");

            Object metadata = readMetadata.invoke(null, path.toFile());
            Iterable<?> directories = (Iterable<?>) getDirectories.invoke(metadata);
            List<String> lines = new ArrayList<String>();

            for (Object directory : directories) {
                Iterable<?> tags = (Iterable<?>) getTags.invoke(directory);
                for (Object tag : tags) {
                    String tagName = String.valueOf(getTagName.invoke(tag));
                    if (isInteresting(tagName)) {
                        String description = String.valueOf(getDescription.invoke(tag));
                        lines.add(tagName + ": " + description);
                    }
                    if (lines.size() >= 6) {
                        break;
                    }
                }
                if (lines.size() >= 6) {
                    break;
                }
            }

            if (lines.isEmpty()) {
                return "EXIF: данные не найдены";
            }
            return "EXIF:\n" + join(lines);
        } catch (Exception ex) {
            return "EXIF: библиотека metadata-extractor не подключена";
        }
    }

    private static boolean isInteresting(String name) {
        return name.contains("Date")
                || name.contains("Model")
                || name.contains("Make")
                || name.contains("Exposure")
                || name.contains("F-Number")
                || name.contains("ISO")
                || name.contains("Focal");
    }

    private static String join(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }
}
