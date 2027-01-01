package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.collection.model.MapModel;
import com.github.simaodiazz.jdc.core.io.ByteArrayInputStream;
import com.github.simaodiazz.jdc.core.io.ByteArrayOutputStream;
import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.ReflectiveCodecProvider;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import com.github.simaodiazz.jdc.core.provider.resolver.ObjectResolver;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.ChainBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FlatBindingFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class MapStandardGeneratorTest {

    private enum Color { RED, GREEN }

    @Test
    public void createsTheMapOfEachType() {
        final Map<Class<?>, Class<?>> expected = Map.of(
                Map.class, LinkedHashMap.class,
                HashMap.class, HashMap.class,
                LinkedHashMap.class, LinkedHashMap.class,
                SortedMap.class, TreeMap.class,
                NavigableMap.class, TreeMap.class,
                TreeMap.class, TreeMap.class,
                java.util.concurrent.ConcurrentMap.class, ConcurrentHashMap.class,
                ConcurrentHashMap.class, ConcurrentHashMap.class
        );

        expected.forEach((requested, created) -> Assertions.assertEquals(created,
                MapStandardGenerator.STANDARD.get(requested).generateFor(String.class, Integer.class).apply(2).getClass()));
    }

    @Test
    public void createsAnEnumMapForTheKeyType() {
        final Map<Color, Integer> map = MapStandardGenerator.ENUM_MAP.generateFor(Color.class, Integer.class).apply(2);
        map.put(Color.GREEN, 2);
        map.put(Color.RED, 1);

        Assertions.assertInstanceOf(EnumMap.class, map);
        Assertions.assertEquals(List.of(Color.RED, Color.GREEN), List.copyOf(map.keySet()));
    }

    @Test
    public void writeMapAndReadItWithAGeneratedMap() {
        final Codec<Integer> number = Codec.of(DataOutputStream::writeInt, DataInputStream::readInt);
        final MapCodec<Integer, Integer> codec = new MapCodec<>(number, number,
                MapStandardGenerator.TREE_MAP.generateFor(Integer.class, Integer.class));
        final Map<Integer, Integer> map = Map.of(2, 20, 1, 10);

        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(16);
        codec.encode(DataOutputStream.of(bytes), map);
        final Map<Integer, Integer> decoded = codec.decode(DataInputStream.of(new ByteArrayInputStream(bytes)));

        Assertions.assertInstanceOf(TreeMap.class, decoded);
        Assertions.assertEquals(map, decoded);
    }

    @Test
    public void writeMapFieldAndReadIt() {
        final CodecProvider provider = ReflectiveCodecProvider.builder()
                .resolver(p -> new MapResolver(p, MapStandardGenerator.STANDARD))
                .resolver(p -> new ObjectResolver(p, FlatBindingFactory.standard(), new ChainBindingFactory()))
                .build();
        final Codec<MapModel> codec = provider.codecFor(TypeContext.onlyType(MapModel.class));
        final MapModel model = new MapModel(new HashMap<>(Map.of("a", "1")));

        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(64);
        codec.encode(DataOutputStream.of(bytes), model);
        final MapModel decoded = codec.decode(DataInputStream.of(new ByteArrayInputStream(bytes)));

        Assertions.assertEquals(model.map, decoded.map);
    }
}
