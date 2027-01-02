package com.github.simaodiazz.jdc.core.io;

import java.nio.charset.StandardCharsets;

final class DataInputStreamImpl extends DataInputStream {

    public DataInputStreamImpl(ByteArrayInputStream stream) {
        super(stream);
    }

    @Override
    public boolean readBoolean() {
        return stream.readByte() != 0;
    }

    @Override
    public char readChar() {
        return (char) readShort();
    }

    @Override
    public short readShort() {
        final short value = (short) VarHandles.SHORT.get(stream.arr, stream.pos);
        stream.pos += Short.BYTES;
        return value;
    }

    @Override
    public int readInt() {
        final int value = (int) VarHandles.INT.get(stream.arr, stream.pos);
        stream.pos += Integer.BYTES;
        return value;
    }

    @Override
    public int readVarInt() {
        int result = 0, shift = 0;
        byte b;
        do {
            b = readByte();
            result |= ((b & 0xFF) >>> 1) << shift;
            shift += 7;
        } while (shift < 35 && (b & 1) != 0);
        return result;
    }

    @Override
    public long readLong() {
        final long value = (long) VarHandles.LONG.get(stream.arr, stream.pos);
        stream.pos += Long.BYTES;
        return value;
    }

    @Override
    public long readVarLong() {
        long result = 0;
        int shift = 0;
        byte b;
        do {
            b = readByte();
            result |= (long) ((b & 0xFF) >>> 1) << shift;
            shift += 7;
        } while (shift < 70 && (b & 1) != 0);
        return result;
    }

    @Override
    public float readFloat() {
        final int val = readInt();
        return Float.intBitsToFloat(val);
    }

    @Override
    public double readDouble() {
        final long val = readLong();
        return Double.longBitsToDouble(val);
    }

    @Override
    public byte[] readByteArray() {
        final int n = readLength();
        return n < 0 ? null : readBytes(n);
    }

    @Override
    public boolean[] readBooleanArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final boolean[] values = new boolean[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readBoolean();
        return values;
    }

    @Override
    public char[] readCharArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final char[] values = new char[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readChar();
        return values;
    }

    @Override
    public short[] readShortArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final short[] values = new short[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readShort();
        return values;
    }

    @Override
    public int[] readIntArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final int[] values = new int[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readInt();
        return values;
    }

    @Override
    public int[] readVarIntArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final int[] values = new int[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readVarInt();
        return values;
    }

    @Override
    public long[] readLongArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final long[] values = new long[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readLong();
        return values;
    }

    @Override
    public long[] readVarLongArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final long[] values = new long[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readVarLong();
        return values;
    }

    @Override
    public float[] readFloatArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final float[] values = new float[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readFloat();
        return values;
    }

    @Override
    public double[] readDoubleArray() {
        final int n = readLength();
        if (n < 0)
            return null;
        final double[] values = new double[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readDouble();
        return values;
    }
}
