package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public final class FlatBindingResolver implements FieldBindingResolver {

    @Override
    public boolean supports(@NotNull FieldContext context) {
        return context.type() != context.field().getType();
    }

    @SuppressWarnings("unchecked")
    @Override
    public @NotNull FieldBinding create(@NotNull FieldContext context) {
        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
                final Object decoded = context.codec().decode(stream);
                try {
                    context.field().set(instance, decoded);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void extract(@NotNull DataOutputStream stream, Object instance) {
                try {
                    final Object assigned = context.field().get(instance);
                    context.codec().encode(stream, assigned);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
