package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.model.AccountModel;
import com.github.simaodiazz.jdc.core.model.NodeModel;
import com.github.simaodiazz.jdc.core.model.UserModel;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecRegistry;
import com.github.simaodiazz.jdc.core.provider.UnresolvableTypeException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

public final class ObjectMapperTest {

    @Test
    void encodesAndDecodesAnObject() {
        final ObjectMapper mapper = ObjectMapperFactory.create();
        final UserModel user = new UserModel();
        user.name = "Ana";
        user.age = 30;
        user.scores = new int[][] { { 1, 2 }, { } };

        final UserModel decoded = mapper.decode(UserModel.class, mapper.encode(user));

        Assertions.assertEquals("Ana", decoded.name);
        Assertions.assertEquals(30, decoded.age);
        Assertions.assertArrayEquals(user.scores, decoded.scores);
    }

    @Test
    void encodesAndDecodesAChain() {
        final ObjectMapper mapper = ObjectMapperFactory.create();
        final NodeModel head = new NodeModel();
        head.value = 1;
        head.next = new NodeModel();
        head.next.value = 2;

        final NodeModel decoded = mapper.decode(NodeModel.class, mapper.encode(head));

        Assertions.assertEquals(1, decoded.value);
        Assertions.assertEquals(2, decoded.next.value);
        Assertions.assertNull(decoded.next.next);
    }

    @Test
    void usesACustomCodec() {
        final Codec<UUID> uuid = Codec.of(
                (stream, value) -> {
                    stream.writeLong(value.getMostSignificantBits());
                    stream.writeLong(value.getLeastSignificantBits());
                },
                stream -> new UUID(stream.readLong(), stream.readLong()));
        final ObjectMapper mapper = ObjectMapperFactory.builder()
                .registry(() -> CodecRegistry.builder()
                        .standards()
                        .codec(UUID.class, uuid)
                        .build()
                )
                .stream(stream -> stream.initialCapacity(8))
                .build();
        final AccountModel account = new AccountModel();
        account.id = UUID.randomUUID();

        final AccountModel decoded = mapper.decode(AccountModel.class, mapper.encode(account));

        Assertions.assertEquals(account.id, decoded.id);
    }

    @Test
    void failsWithoutResolvers() {
        final ObjectMapper mapper = ObjectMapperFactory.builder()
                .resolvers(ResolversConfigurer::disableDefaults)
                .build();

        Assertions.assertThrows(UnresolvableTypeException.class, () -> mapper.encode(new UserModel()));
    }
}
