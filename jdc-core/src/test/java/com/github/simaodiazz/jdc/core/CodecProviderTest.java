package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.io.ByteArrayInputStream;
import com.github.simaodiazz.jdc.core.io.ByteArrayOutputStream;
import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.model.NodeModel;
import com.github.simaodiazz.jdc.core.model.UserModel;
import com.github.simaodiazz.jdc.core.provider.*;
import com.github.simaodiazz.jdc.core.provider.resolver.ArrayResolver;
import com.github.simaodiazz.jdc.core.provider.resolver.ObjectResolver;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.ChainBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FlatBindingFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class CodecProviderTest {

    private static final String HELLO_WORLD = "Hello, World";
    private static final UserModel USER_MODEL_TEST = new UserModel(null, 18);

    @Test
    public void writeStringAndReadIt() {
        final CodecRegistry registry = CodecRegistry.builder().standards().build();
        final TypeContext type = TypeContext.onlyType(String.class);
        final Codec<String> codec = registry.codecFor(type);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        final DataOutputStream dataOutput = DataOutputStream.of(byteOutput);
        Assertions.assertNotNull(codec);
        codec.encode(dataOutput, HELLO_WORLD);

        final byte [] bytes = byteOutput.toByteArray();

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(bytes);
        final DataInputStream dataInput = DataInputStream.of(byteInput);
        final String decoded = codec.decode(dataInput);

        Assertions.assertEquals(HELLO_WORLD, decoded);
    }

    @Test
    public void writeUserModelWithGenerationAndReadIt() {
        final UserModel decoded = writeAndReadUserModel();
        Assertions.assertEquals(USER_MODEL_TEST.name, decoded.name);
        Assertions.assertEquals(USER_MODEL_TEST.age, decoded.age);
    }

    @Test
    public void writeIntArrayAndReadIt() {
        final int[] arr = new int[] { 1, 2, 3, 4, 5 };
        final CodecProvider provider = standardProvider();
        final TypeContext type = TypeContext.onlyType(int[].class);
        final Codec<int[]> codec = provider.codecFor(type);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(DataOutputStream.of(byteOutput), arr);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        Assertions.assertArrayEquals(arr,codec.decode(DataInputStream.of(byteInput)));
    }

    @Test
    public void writeUserArrayAndReadIt() {
        final UserModel[] users = { USER_MODEL_TEST, new UserModel("Ana", 30) };
        final CodecProvider provider = standardProvider();
        final TypeContext typeContext = TypeContext.onlyType(UserModel[].class);
        final Codec<UserModel[]> codec = provider.codecFor(typeContext);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(DataOutputStream.of(byteOutput), users);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        final UserModel[] decoded = codec.decode(DataInputStream.of(byteInput));

        Assertions.assertEquals(users.length, decoded.length);
        for (int i = 0; i < users.length; i++) {
            Assertions.assertEquals(users[i].getName(), decoded[i].getName());
            Assertions.assertEquals(users[i].getAge(), decoded[i].getAge());
        }
    }

    @Test
    public void writeSingleNodeAndReadIt() {
        final NodeModel node = new NodeModel(7, null);
        assertNodeEquals(node, writeAndRead(NodeModel.class, node));
    }

    @Test
    public void writeNodeAndReadIt() {
        final NodeModel node = new NodeModel(1, new NodeModel(2, new NodeModel(3, null)));

        assertNodeEquals(node, writeAndRead(NodeModel.class, node));
    }

    @Test
    public void writeNodeArrayAndReadIt() {
        final NodeModel[] nodes = { new NodeModel(1, new NodeModel(2, null)) };

        final NodeModel[] decoded = writeAndRead(NodeModel[].class, nodes);

        Assertions.assertEquals(nodes.length, decoded.length);
        for (int i = 0; i < nodes.length; i++)
            assertNodeEquals(nodes[i], decoded[i]);
    }

    @Test
    public void writeLongNodeChainAndReadIt() {
        NodeModel node = null;
        for (int i = 100_000; i > 0; i--)
            node = new NodeModel(i, node);

        assertNodeEquals(node, writeAndRead(NodeModel.class, node));
    }

    private static CodecProvider standardProvider() {
        return ReflectiveCodecProvider.builder()
                .resolver(ArrayResolver::new)
                .resolver(provider -> new ObjectResolver(provider, FlatBindingFactory.standard(), new ChainBindingFactory()))
                .build();
    }

    private static <T> T writeAndRead(Class<T> clazz, T value) {
        final CodecProvider provider = standardProvider();
        final TypeContext type = TypeContext.onlyType(clazz);
        final Codec<T> codec = provider.codecFor(type);

        final ByteArrayOutputStream bytesOutput = new ByteArrayOutputStream(100);
        Assertions.assertNotNull(codec);

        final DataOutputStream output = DataOutputStream.of(bytesOutput);
        codec.encode(output, value);

        final ByteArrayInputStream bytesInput = new ByteArrayInputStream(bytesOutput);
        final DataInputStream input = DataInputStream.of(bytesInput);
        return codec.decode(input);
    }

    private static void assertNodeEquals(NodeModel expected, NodeModel actual) {
        while (expected != null) {
            Assertions.assertNotNull(actual);
            Assertions.assertEquals(expected.value, actual.value);
            expected = expected.next;
            actual = actual.next;
        }
        Assertions.assertNull(actual);
    }

    private static UserModel writeAndReadUserModel() {
        final CodecProvider provider = standardProvider();

        final TypeContext type = TypeContext.onlyType(UserModel.class);
        final Codec<UserModel> codec = provider.codecFor(type);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(DataOutputStream.of(byteOutput), USER_MODEL_TEST);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        return codec.decode(DataInputStream.of(byteInput));
    }
}
