package ru.labb3.viewer.model;

public interface ImageIterator {

    boolean isEmpty();

    int size();

    int getIndex();

    ImageEntry current();

    ImageEntry next();

    ImageEntry previous();

    ImageEntry first();

    ImageEntry last();
}
