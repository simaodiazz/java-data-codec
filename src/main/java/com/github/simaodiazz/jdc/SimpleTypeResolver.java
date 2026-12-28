package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public final class SimpleTypeResolver extends ProviderAwareResolver {

    public SimpleTypeResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return true;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public void resolve(@NotNull ResolveContext context) {
        final Class<?> fieldType = context.field().getType();

        final Codec codec = provider.codecFor(fieldType);
        if (codec == null)
            throw new CodecMissingException(fieldType);

        final Class<?> type = context.type();
        final DeferredCodec<?> deferred = context.deferred();
        TypeCodec original =
                (TypeCodec) deferred.setCodecIfNull(() -> (TypeCodec) new TypeCodec<>(fieldType, new ArrayList<>()));

        final FieldBinding binding = new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
                try {
                    int remain = stream.available();
                    if (remain == 0) // TODO weak validation
                        return;
                    final Object decoded = codec.decode(stream);
                    field.set(instance, decoded);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void extract(@NotNull DataOutputStream stream, Object instance) {
                try {
                    final Object value = field.get(instance);
                    if (value != null)
                        codec.encode(stream, value);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };


    }
}
