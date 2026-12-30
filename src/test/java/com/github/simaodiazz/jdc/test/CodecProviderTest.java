package com.github.simaodiazz.jdc.test;

import com.github.simaodiazz.jdc.*;
import com.github.simaodiazz.jdc.core.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

public final class CodecProviderTest {

    private static final String HELLO_WORLD = "Hello, World";
    private static final UserModel USER_MODEL_TEST = new UserModel(null, 18);

    @Test
    public void writeStringAndReadIt() {
        final CodecRegistry registry = CodecRegistry.builder().standards().build();
        final Codec<String> codec = registry.codecFor(String.class);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        final DataOutputStream dataOutput = new DataOutputStreamImpl(byteOutput);
        Assertions.assertNotNull(codec);
        codec.encode(dataOutput, HELLO_WORLD);

        final byte [] bytes = byteOutput.toByteArray();

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(bytes);
        final DataInputStream dataInput = new DataInputStreamImpl(byteInput);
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
        final CodecRegistry registry = CodecRegistry.builder().standards().build();
        final CodecProvider provider = ReflectiveCodecProvider.builder().standard().build();
        final Codec<int[]> codec = provider.codecFor(int[].class);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), arr);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        Assertions.assertArrayEquals(arr,codec.decode(new DataInputStreamImpl(byteInput)));
    }

    @Test
    public void writeUserArrayAndReadIt() {
        final UserModel[] users = { USER_MODEL_TEST, new UserModel("Ana", 30) };
        final CodecProvider provider = ReflectiveCodecProvider.builder().standard().build();
        final Codec<UserModel[]> codec = provider.codecFor(UserModel[].class);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), users);
        System.out.println(Arrays.toString(byteOutput.toByteArray()));

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        final UserModel[] decoded = codec.decode(new DataInputStreamImpl(byteInput));

        Assertions.assertEquals(users.length, decoded.length);
        for (int i = 0; i < users.length; i++) {
            Assertions.assertEquals(users[i].getName(), decoded[i].getName());
            Assertions.assertEquals(users[i].getAge(), decoded[i].getAge());
        }
    }

    @Test
    public void writeSingleNodeAndReadIt() {
        final Node node = new Node(7, null);
        assertNodeEquals(node, writeAndRead(Node.class, node));
    }

    @Test
    public void writeNodeAndReadIt() {
        final Node node = new Node(1, new Node(2, new Node(3, null)));

        assertNodeEquals(node, writeAndRead(Node.class, node));
    }

    @Test
    public void writeNodeArrayAndReadIt() {
        final Node[] nodes = { new Node(1, new Node(2, null)) };

        final Node[] decoded = writeAndRead(Node[].class, nodes);

        Assertions.assertEquals(nodes.length, decoded.length);
        for (int i = 0; i < nodes.length; i++)
            assertNodeEquals(nodes[i], decoded[i]);
    }

    @Test
    public void writeContactListAndReadIt() {
        final Contacts contacts = new Contacts(List.of(
                new Contact("Ana", "910000001")
        ));

        final Contacts decoded = writeAndRead(Contacts.class, contacts);

        Assertions.assertEquals(contacts.list.size(), decoded.list.size());
        for (int i = 0; i < contacts.list.size(); i++) {
            Assertions.assertEquals(contacts.list.get(i).name, decoded.list.get(i).name);
            Assertions.assertEquals(contacts.list.get(i).phone, decoded.list.get(i).phone);
        }
    }

    @Test
    public void writeLongNodeChainAndReadIt() {
        Node node = null;
        for (int i = 100_000; i > 0; i--)
            node = new Node(i, node);

        assertNodeEquals(node, writeAndRead(Node.class, node));
    }

    private static <T> T writeAndRead(Class<T> type, T value) {
        final CodecProvider provider = ReflectiveCodecProvider.builder().standard().build();
        final Codec<T> codec = provider.codecFor(type);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), value);
        System.out.println(Arrays.toString(byteOutput.toByteArray()));

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        return codec.decode(new DataInputStreamImpl(byteInput));
    }

    private static void assertNodeEquals(Node expected, Node actual) {
        while (expected != null) {
            Assertions.assertNotNull(actual);
            Assertions.assertEquals(expected.value, actual.value);
            expected = expected.next;
            actual = actual.next;
        }
        Assertions.assertNull(actual);
    }

    private static UserModel writeAndReadUserModel() {
        final ReflectiveCodecProvider.Builder providerBuilder = ReflectiveCodecProvider.builder().standard();
        final CodecProvider provider = providerBuilder.build();

        final Codec<UserModel> codec = provider.codecFor(UserModel.class);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), USER_MODEL_TEST);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        return codec.decode(new DataInputStreamImpl(byteInput));
    }
}
