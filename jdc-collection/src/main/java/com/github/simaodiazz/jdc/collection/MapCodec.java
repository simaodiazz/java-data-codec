package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

public final class MapCodec<K, V> implements Codec<Map<K, V>> {

    private final Codec<K> keyCodec;
    private final Codec<V> valueCodec;
    private final IntFunction<Map<K, V>> supplier;

    public MapCodec(Codec<K> keyCodec, Codec<V> valueCodec, IntFunction<Map<K, V>> supplier) {
        this.keyCodec = keyCodec;
        this.valueCodec = valueCodec;
        this.supplier = supplier;
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull Map<K, V> value) {
        int n = value.size();
        stream.writeLength(n);
        for (final Map.Entry<K, V> entry : value.entrySet()) {
            keyCodec.encode(stream, entry.getKey());
            valueCodec.encode(stream, entry.getValue());
        }
    }

    @Override
    public Map<K, V> decode(@NotNull DataInputStream stream) {
        final int n = stream.readLength();
        final Map<K, V> map = supplier.apply(n);
        for (int i = 0; i < n; i++) {
            final K key = keyCodec.decode(stream);
            final V value = valueCodec.decode(stream);
            map.put(key, value);
        }
        return map;
    }
}
