package ru.labb3.viewer.model;

public class ArrayImageIterator implements ImageIterator {
    private final ImageEntry[] items;
    private int index;

    public ArrayImageIterator(ImageEntry[] items) {
        this.items = items == null ? new ImageEntry[0] : items;
        this.index = 0;
    }

    @Override
    public boolean isEmpty() {
        return items.length == 0;
    }

    @Override
    public int size() {
        return items.length;
    }

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public ImageEntry current() {
        return isEmpty() ? null : items[index];
    }

    @Override
    public ImageEntry next() {
        if (isEmpty()) {
            return null;
        }
        index = (index + 1) % items.length;
        return items[index];
    }

    @Override
    public ImageEntry previous() {
        if (isEmpty()) {
            return null;
        }
        index = (index - 1 + items.length) % items.length;
        return items[index];
    }

    @Override
    public ImageEntry first() {
        if (isEmpty()) {
            return null;
        }
        index = 0;
        return items[index];
    }

    @Override
    public ImageEntry last() {
        if (isEmpty()) {
            return null;
        }
        index = items.length - 1;
        return items[index];
    }
}
