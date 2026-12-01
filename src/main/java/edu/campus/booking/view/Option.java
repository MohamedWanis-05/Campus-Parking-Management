package edu.campus.booking.view;

/** A labelled choice for combo boxes, so "All" can be offered without null items. */
public final class Option<T> {
    private final String label;
    private final T value;

    public Option(String label, T value) {
        this.label = label;
        this.value = value;
    }

    public T getValue() { return value; }

    @Override
    public String toString() { return label; }
}
