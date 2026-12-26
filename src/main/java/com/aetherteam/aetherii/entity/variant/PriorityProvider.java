package com.aetherteam.aetherii.entity.variant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public interface PriorityProvider<C, P extends Predicate<C>> {
    record Selector<C, P extends Predicate<C>>(Optional<P> condition, int priority) {}

    List<Selector<C, P>> selectors();

    static <T, C> List<T> select(Stream<T> values, Function<T, PriorityProvider<C, ?>> provider, C context) {
        record Entry<T, C>(T value, Selector<C, ?> selector) {}
        List<Entry<T, C>> entries = new ArrayList<>();
        values.forEachOrdered(value -> provider.apply(value).selectors().forEach(selector -> entries.add(new Entry<>(value, selector))));
        entries.sort(Comparator.comparingInt((Entry<T, C> e) -> e.selector().priority()).reversed());
        List<T> matches = new ArrayList<>();
        int priority = Integer.MIN_VALUE;
        for (var entry : entries) {
            var selector = entry.selector();
            if (selector.priority() < priority) break;
            if (selector.condition().isEmpty() || selector.condition().get().test(context)) {
                matches.add(entry.value());
                priority = selector.priority();
            }
        }
        return matches;
    }
}
