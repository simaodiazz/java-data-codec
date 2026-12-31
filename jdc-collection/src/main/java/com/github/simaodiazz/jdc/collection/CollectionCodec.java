package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecRef;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.IntFunction;

public final class CollectionCodec<T> implements Codec<Collection<T>> {

    private final CodecRef<T> codec;
    private final IntFunction<Collection<T>> supplier;

    public CollectionCodec(@NotNull CodecRef<T> codec, @NotNull IntFunction<Collection<T>> supplier) {
        this.codec = codec;
        this.supplier = supplier;
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull Collection<T> collection) {
        int n = collection.size();
        stream.writeInt(n);
        for (final T element : collection)
            codec.encode(stream, element);
    }

    @Override
    public Collection<T> decode(@NotNull DataInputStream stream) {
        int n = stream.readInt();
        final Collection<T> collection = supplier.apply(n);
        for (int i = 0; i < n; i++) {
            final T decoded = codec.decode(stream);
            collection.add(decoded);
        }
        return collection;
    }
}
