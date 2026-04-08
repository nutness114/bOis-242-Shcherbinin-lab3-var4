package ru.labb3.viewer.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImageCollection {
    private final ImageEntry[] items;

    public ImageCollection(List<ImageEntry> items) {
        List<ImageEntry> safeCopy = new ArrayList<ImageEntry>(items);
        this.items = safeCopy.toArray(new ImageEntry[safeCopy.size()]);
    }

    public ImageIterator iterator() {
        return new ArrayImageIterator(items);
    }

    public List<ImageEntry> asList() {
        List<ImageEntry> list = new ArrayList<ImageEntry>();
        Collections.addAll(list, items);
        return Collections.unmodifiableList(list);
    }
}
