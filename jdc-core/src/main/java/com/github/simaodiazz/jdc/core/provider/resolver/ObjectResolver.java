package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FieldBinding;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FlatBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.NodeBindingFactory;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecMissingException;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.CodecRef;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ObjectResolver extends ProviderAwareResolver {

    private final ThreadLocal<Map<Type, Codec<?>>> threadLocal = ThreadLocal.withInitial(HashMap::new);

    private final FlatBindingFactory flatBindingFactory;
    private final NodeBindingFactory nodeBindingFactory;

    public ObjectResolver(@NotNull CodecProvider provider, @NotNull FlatBindingFactory flatBindingFactory, @NotNull NodeBindingFactory nodeBindingFactory) {
        super(provider);
        this.flatBindingFactory = flatBindingFactory;
        this.nodeBindingFactory = nodeBindingFactory;
    }

    @Override
    public boolean supports(@NotNull TypeContext context) {
        return context.type() instanceof Class<?>;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        final Type type = context.type();
        final var pendings = threadLocal.get();
        final Codec<?> existing = pendings.get(type);
        if (existing != null)
            return (Codec<T>) existing;
        final Class<T> clazz = (Class<T>) type;
        final CompositeCodec<T> body = new CompositeCodec<>(clazz);
        final CompositeCodec<T> deferred = new CompositeCodec<>(clazz);
        pendings.put(clazz, deferred);
        try {
            for (Class<?> curr = clazz; curr.getSuperclass() != null && curr != Object.class; curr = curr.getSuperclass()) {
                final Field[] fields = curr.getDeclaredFields();
                for (final Field field : fields) {
                    final boolean hasStaticModifier = (field.getModifiers() & Modifier.STATIC) != 0;
                    if (hasStaticModifier)
                        continue;
                    field.setAccessible(true);
                    final Type fieldType = field.getGenericType();
                    FieldBinding binding;
                    if (fieldType == type) {
                        binding = nodeBindingFactory.create(CodecRef.from(body), field);
                    } else {
                        final TypeContext fieldContext = new FieldContext(fieldType, field);
                        final CodecRef<?> codec = provider.codecFor(fieldContext);
                        if (codec == null)
                            throw new CodecMissingException(fieldType);
                        binding = flatBindingFactory.create(codec, field);
                        body.bindings.add(binding);
                    }
                    deferred.bindings.add(binding);
                }
            }
            return deferred;
        } finally {
            pendings.remove(clazz);
        }
    }

    private static final class CompositeCodec<T> implements Codec<T> {

        private final Class<?> clazz;
        public final List<FieldBinding> bindings;

        public CompositeCodec(Class<?> clazz) {
            this.clazz = clazz;
            this.bindings = new ArrayList<>();
        }

        @Override
        public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
            bindings.forEach(codec -> codec.extract(stream, value));
        }

        @SuppressWarnings("unchecked")
        @Override
        public T decode(@NotNull DataInputStream stream) {
            try {
                final T instance = (T) clazz.getDeclaredConstructor().newInstance();
                bindings.forEach(codecs -> codecs.inject(stream, instance));
                return instance;
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
