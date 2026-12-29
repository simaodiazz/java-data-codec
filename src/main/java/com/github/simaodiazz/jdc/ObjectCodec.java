package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class ObjectCodec<T> implements Codec<T> {

    private final Class<T> type;
    final List<FieldBinding> bindings;

    ObjectCodec(Class<T> type, List<FieldBinding> bindings) {
        this.type = type;
        this.bindings = bindings;
    }

    ObjectCodec(Class<T> type) {
        this.type = type;
        this.bindings = new ArrayList<>();
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
        bindings.forEach(codec -> codec.extract(stream, value));
    }

    @Override
    public T decode(@NotNull DataInputStream stream) {
        try {
            final T instance = type.getDeclaredConstructor().newInstance();
            bindings.forEach(codecs -> codecs.inject(stream, instance));
            return instance;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
}
