package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.io.ByteArrayCapacityOverflowException;
import com.github.simaodiazz.jdc.core.io.ByteArrayInputStream;
import com.github.simaodiazz.jdc.core.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ByteArrayStreamTest {

    private static final byte VALUE = 10;
    private static final byte[] VALUES = { 10, 20, 30, 40 };
    private static final byte[] VALUES_WITH_2_OFFSET = { 30, 40 };

    @Test
    void writeByteAndReadIt() {
        final ByteArrayOutputStream output = ByteArrayOutputStream.aligned(1);
        output.writeByte(VALUE);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayInputStream.aligned(arr);
        byte readed = input.readByte();
        Assertions.assertEquals(VALUE, readed);
    }

    @Test
    void writeBytesAndReadThem() {
        final ByteArrayOutputStream output = ByteArrayOutputStream.aligned(4);
        output.writeBytes(VALUES);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayInputStream.aligned(arr);
        byte [] readed = input.readAllBytes();
        Assertions.assertArrayEquals(VALUES, readed);
    }

    @Test
    void writeBytesWithOffsetAndReadThem() {
        final ByteArrayOutputStream output = ByteArrayOutputStream.aligned(4);
        output.writeBytes(VALUES, 2, VALUES.length);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayInputStream.aligned(arr);
        byte [] readed = input.readAllBytes();
        Assertions.assertArrayEquals(VALUES_WITH_2_OFFSET, readed);
    }

    @Test
    void writeBytesAndSequentialReadThem() {
        final ByteArrayOutputStream output = ByteArrayOutputStream.aligned(4);
        output.writeBytes(VALUES);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayInputStream.aligned(arr);
        for (final byte value : VALUES)
            Assertions.assertEquals(value, input.readByte());
        Assertions.assertThrows(IndexOutOfBoundsException.class, input::readByte);
    }

    @Test
    void exceedMaximumCapacityOutputBuffer() {
        Assertions.assertThrowsExactly(ByteArrayCapacityOverflowException.class,
                () -> ByteArrayOutputStream.aligned(ByteArrayOutputStream.DEFAULT_MAX_ARRAY_SIZE + 1));
    }
}
