/*
 * framework: org.nrg.framework.generics.GenericUtils
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.framework.generics;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class GenericUtils {
    /**
     * Provides an easy way to convert a typed iterable up to an actual list.
     *
     * @param objects The iterable collection of objects to convert
     * @param <T>     The type of objects in the iterable
     *
     * @return A typed list of objects from the iterable
     */
    public static <T> List<T> convertToTypedList(final @Nonnull Iterable<T> objects) {
        return StreamSupport.stream(objects.spliterator(), false).collect(Collectors.toList());
    }

    /**
     * Converts an untyped iterable to a list typed with the specified class. Note that this method filters the objects in
     * the iterable and omits any objects that are <em>not</em> instances of the specified type.
     *
     * @param objects The iterable collection of objects to convert
     * @param <T>     The type of objects in the iterable
     *
     * @return A typed list of objects from the iterable
     */
    public static <T> List<T> convertToTypedList(final @Nonnull Iterable<?> objects, final Class<T> clazz) {
        return StreamSupport.stream(objects.spliterator(), false)
                            .filter(clazz::isInstance)
                            .map(clazz::cast)
                            .collect(Collectors.toList());
    }

    /**
     * Converts an untyped map to a map typed with the specified classes. Note that this method filters the objects in the
     * map and omits any entries where the key and value are <em>not</em> instances of the specified types.
     *
     * @param objects The map of objects to convert
     * @param <K>     The type of objects used as the map keys
     * @param <V>     The type of objects used as the map values
     *
     * @return A typed map of objects from the source map
     */
    public static <K, V> Map<K, V> convertToTypedMap(final @Nonnull Map<?, ?> objects, final Class<K> keyClazz, final Class<V> valueClazz) {
        return objects.entrySet().stream()
                      .filter(entry -> keyClazz.isInstance(entry.getKey()) && valueClazz.isInstance(entry.getValue()))
                      .collect(Collectors.toMap(entry -> keyClazz.cast(entry.getKey()), entry -> valueClazz.cast(entry.getValue())));
    }
}
