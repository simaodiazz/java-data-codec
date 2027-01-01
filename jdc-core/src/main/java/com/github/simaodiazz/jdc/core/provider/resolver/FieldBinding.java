package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public interface FieldBinding {

    void inject(@NotNull DataInputStream stream, @NotNull Object instance);

    void extract(@NotNull Object instance, @NotNull DataOutputStream stream);

    final class Builder {
        private BiConsumer<DataInputStream, Object> injector;
        private BiConsumer<Object, DataOutputStream> extractor;

        private Builder() {
        }

        public Builder injector(@NotNull BiConsumer<DataInputStream, Object> injector) {
            this.injector = injector;
            return this;
        }

        public Builder extractor(@NotNull BiConsumer<Object, DataOutputStream> extractor) {
            this.extractor = extractor;
            return this;
        }

        public @NotNull FieldBinding build() {
            return new FieldBinding() {
                @Override
                public void inject(@NotNull DataInputStream stream, @NotNull Object instance) {
                    injector.accept(stream, instance);
                }

                @Override
                public void extract(@NotNull Object instance, @NotNull DataOutputStream stream) {
                    extractor.accept(instance, stream);
                }
            };
        }
    }

    static @NotNull Builder builder() {
        return new Builder();
    }
}
