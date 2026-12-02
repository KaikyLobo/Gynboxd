package br.edu.pucgo.gynboxd.home;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public final class SectionState<T> {
    public enum Status { LOADING, CONTENT, EMPTY, ERROR }
    public final Status status;
    public final List<T> items;

    private SectionState(Status status, List<T> items) {
        this.status = status;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
    }

    public static <T> SectionState<T> initial() { return new SectionState<>(Status.LOADING, Collections.emptyList()); }
    public SectionState<T> loading() { return new SectionState<>(Status.LOADING, items); }
    public SectionState<T> success(List<T> items) {
        return new SectionState<>(items.isEmpty() ? Status.EMPTY : Status.CONTENT, items);
    }
    public SectionState<T> failure() { return new SectionState<>(Status.ERROR, items); }
}
