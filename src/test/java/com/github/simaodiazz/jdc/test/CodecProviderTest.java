package com.github.simaodiazz.jdc.test;

import com.github.simaodiazz.jdc.*;
import com.github.simaodiazz.jdc.core.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CodecProviderTest {

    private static final String HELLO_WORLD = "Hello, World";
    private static final UserModel USER_MODEL_TEST = new UserModel("Simão", 18, new UserModel("Teste", 20, null));

    @Test
    public void writeStringAndReadIt() {
        final CodecRegistry registry = CodecRegistry.builder().standards().build();
        final var codec = registry.codecFor(String.class);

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
    public void writeUserModelAndReadIt() {
        Assertions.assertThrowsExactly(CodecMissingException.class, () -> writeAndReadUserModel(false));
    }

    @Test
    public void writeUserModelWithGenerationAndReadIt() {
        final UserModel decoded = writeAndReadUserModel(true);
        Assertions.assertEquals(USER_MODEL_TEST.name, decoded.name);
        Assertions.assertEquals(USER_MODEL_TEST.age, decoded.age);
        Assertions.assertEquals(USER_MODEL_TEST.node.name, decoded.node.name);
        Assertions.assertEquals(USER_MODEL_TEST.node.age, decoded.node.age);
    }

    @Test
    public void writeIntArrayAndReadIt() {
        final int[] arr = new int[] { 1, 2, 3, 4, 5 };
        final CodecRegistry registry = CodecRegistry.builder().standards().build();
        final CodecProvider provider = ReflectiveCodecProvider.builder().standard().generateInMissing().build();
        final Codec<int[]> codec = provider.codecFor(int[].class);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), arr);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        Assertions.assertArrayEquals(arr,codec.decode(new DataInputStreamImpl(byteInput)));
    }

    @Test
    public void writeUserArrayAndReadIt() {
        final UserModel[] users = { USER_MODEL_TEST, new UserModel("Ana", 30, null) };
        final CodecProvider provider = ReflectiveCodecProvider.builder().standard().generateInMissing().build();
        final Codec<UserModel[]> codec = provider.codecFor(UserModel[].class);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), users);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        final UserModel[] decoded = codec.decode(new DataInputStreamImpl(byteInput));

        Assertions.assertEquals(users.length, decoded.length);
        for (int i = 0; i < users.length; i++) {
            Assertions.assertEquals(users[i].getName(), decoded[i].getName());
            Assertions.assertEquals(users[i].getAge(), decoded[i].getAge());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void writeListAndReadIt() {
        final ArrayList<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        final CodecProvider provider = ReflectiveCodecProvider.builder().standard().generateInMissing().build();
        final Codec<ArrayList<Integer>> codec = provider.codecFor((Class<ArrayList<Integer>>) list.getClass());

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), list);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        Assertions.assertEquals(list, codec.decode(new DataInputStreamImpl(byteInput)));
    }

    private static UserModel writeAndReadUserModel(boolean generateMissing) {
        final ReflectiveCodecProvider.Builder providerBuilder = ReflectiveCodecProvider.builder().standard();
        if (generateMissing)
            providerBuilder.generateInMissing();
        final CodecProvider provider = providerBuilder.build();

        final Codec<UserModel> codec = provider.codecFor(UserModel.class);
        Assertions.assertNotNull(codec);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        codec.encode(new DataOutputStreamImpl(byteOutput), USER_MODEL_TEST);
        System.out.println(Arrays.toString(byteOutput.toByteArray()));

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput.toByteArray());
        return codec.decode(new DataInputStreamImpl(byteInput));
    }
}
