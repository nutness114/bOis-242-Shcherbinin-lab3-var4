package ru.labb3.viewer.model;

public enum ImageFilter {
    ALL("Все файлы", null),
    JPG("JPG / JPEG", new String[]{".jpg", ".jpeg"}),
    PNG("PNG", new String[]{".png"}),
    GIF("GIF", new String[]{".gif"});

    private final String title;
    private final String[] extensions;

    ImageFilter(String title, String[] extensions) {
        this.title = title;
        this.extensions = extensions;
    }

    public boolean matches(String fileName) {
        if (extensions == null) {
            return true;
        }

        String lowerName = fileName.toLowerCase();
        for (String extension : extensions) {
            if (lowerName.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return title;
    }
}
