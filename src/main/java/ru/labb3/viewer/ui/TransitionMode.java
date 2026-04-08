package ru.labb3.viewer.ui;

public enum TransitionMode {
    FADE("Исчезание / появление"),
    SLIDE("Сдвиг");

    private final String title;

    TransitionMode(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
