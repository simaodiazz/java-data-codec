package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public final class ChainBindingResolver implements FieldBindingResolver {

    @Override
    public boolean supports(@NotNull FieldContext context) {
        return context.type() == context.field().getType();
    }

    @SuppressWarnings("unchecked")
    @Override
    public @NotNull FieldBinding create(@NotNull FieldContext context) {
        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
                Object curr = instance;
                while (stream.readBoolean()) {
                    try {
                        final Object decoded = context.codec().decode(stream);
                        context.field().set(curr, decoded);
                        curr = decoded;
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            public void extract(@NotNull DataOutputStream stream, Object instance) {
                try {
                    Object current = context.field().get(instance);
                    while (current != null) {
                        stream.writeBoolean(true);
                        context.codec().encode(stream, current);
                        current = context.field().get(current);
                    }
                    stream.writeBoolean(false);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
