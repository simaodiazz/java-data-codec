package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.io.*;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.CodecRef;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import org.jetbrains.annotations.NotNull;

final class ObjectMapperImpl implements ObjectMapper {

    private final CodecProvider provider;
    private final int initialCapacity;

    ObjectMapperImpl(@NotNull CodecProvider provider, int initialCapacity) {
        this.provider = provider;
        this.initialCapacity = initialCapacity;
    }

    @Override
    public <T> byte @NotNull [] encode(@NotNull T instance) {
        final Class<?> clazz = instance.getClass();
        final TypeContext type = TypeContext.onlyType(clazz);
        final CodecRef<T> codec = provider.codecFor(type);
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(initialCapacity);
        final DataOutputStream data = DataOutputStream.of(bytes);
        codec.encode(data, instance);
        return bytes.toByteArray();
    }

    @Override
    public <T> @NotNull T decode(@NotNull Class<T> clazz, byte @NotNull [] encoded) {
        final TypeContext type = TypeContext.onlyType(clazz);
        final CodecRef<T> codec = provider.codecFor(type);
        final ByteArrayInputStream bytes = new ByteArrayInputStream(encoded);
        final DataInputStream data = DataInputStream.of(bytes);
        return codec.decode(data);
    }
}
