package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class TypeCodec<T> implements Codec<T> {

    protected final Class<T> type;
    protected final List<FieldBinding> codecs;

    public TypeCodec(Class<T> type, List<FieldBinding> codecs) {
        this.type = type;
        this.codecs = codecs;
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
        codecs.forEach(codec -> codec.extract(stream, value));
    }

    @Override
    public T decode(@NotNull DataInputStream stream) {
        try {
            final T instance = type.getDeclaredConstructor().newInstance();
            codecs.forEach(codecs -> codecs.inject(stream, instance));
            return instance;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    private static final class Builder {

    }
}
