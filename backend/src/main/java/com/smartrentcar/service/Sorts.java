package com.smartrentcar.service;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

final class Sorts {
    private Sorts() {
    }

    static <T, U extends Comparable<? super U>> List<T> desc(List<T> rows, Function<T, U> keyExtractor) {
        return rows.stream()
                .sorted(Comparator.comparing(keyExtractor, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    static <T, U extends Comparable<? super U>> List<T> asc(List<T> rows, Function<T, U> keyExtractor) {
        return rows.stream()
                .sorted(Comparator.comparing(keyExtractor, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
