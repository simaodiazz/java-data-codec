package com.github.simaodiazz.jdc.core.io;

import java.lang.invoke.VarHandle;

final class DataOutputStreamImpl extends DataOutputStream {

    DataOutputStreamImpl(ByteArrayOutputStream stream) {
        super(stream);
    }

    @Override
    public void writeBoolean(boolean val) {
        writeByte(val ? (byte) 1 : 0);
    }

    @Override
    public void writeChar(char val) {
        writeShort((short) val);
    }

    @Override
    public void writeShort(short val) {
        stream.ensureCapacity(Short.BYTES);
        VarHandles.SHORT.set(stream.arr, stream.pos, val);
        stream.pos += Short.BYTES;
    }

    @Override
    public void writeInt(int val) {
        stream.ensureCapacity(Integer.BYTES);
        VarHandles.INT.set(stream.arr, stream.pos, val);
        stream.pos += Integer.BYTES;
    }

    @Override
    public void writeLong(long val) {
        stream.ensureCapacity(Long.BYTES);
        VarHandles.LONG.set(stream.arr, stream.pos, val);
        stream.pos += Long.BYTES;
    }

    @Override
    public void writeFloat(float val) {
        int parsed = Float.floatToIntBits(val);
        writeInt(parsed);
    }

    @Override
    public void writeDouble(double val) {
        long parsed = Double.doubleToLongBits(val);
        writeLong(parsed);
    }

    @Override
    public void writeBoolean(int at, boolean val) {
        if (at >= stream.pos)
            writeBoolean(val);
        else stream.arr[at] = val ? (byte) 1 : 0;
    }

    @Override
    public void writeChar(int at, char val) {
        writeShort(at, (short) val);
    }

    @Override
    public void writeShort(int at, short val) {
        if (at >= stream.pos)
            writeShort(val);
        else VarHandles.SHORT.set(stream.arr, at, val);
    }

    @Override
    public void writeInt(int at, int val) {
        if (at >= stream.pos)
            writeInt(val);
        else VarHandles.INT.set(stream.arr, at, val);
    }

    @Override
    public void writeLong(int at, long val) {
        if (at >= stream.pos)
            writeLong(val);
        else VarHandles.LONG.set(stream.arr, at, val);
    }

    @Override
    public void writeFloat(int at, float val) {
        writeInt(at, Float.floatToIntBits(val));
    }

    @Override
    public void writeDouble(int at, double val) {
        writeLong(at, Double.doubleToLongBits(val));
    }

    @Override
    public void writeByteArray(byte[] values) {
        writeInt(values.length);
        writeBytes(values);
    }

    @Override
    public void writeBooleanArray(boolean[] values) {
        writeInt(values.length);
        for (final boolean value : values)
            writeBoolean(value);
    }

    @Override
    public void writeCharArray(char[] values) {
        writeInt(values.length);
        for (final char value : values)
            writeChar(value);
    }

    @Override
    public void writeShortArray(short[] values) {
        writeInt(values.length);
        for (final short value : values)
            writeShort(value);
    }

    @Override
    public void writeIntArray(int[] values) {
        writeInt(values.length);
        for (final int value : values)
            writeInt(value);
    }

    @Override
    public void writeLongArray(long[] values) {
        writeInt(values.length);
        for (final long value : values)
            writeLong(value);
    }

    @Override
    public void writeFloatArray(float[] values) {
        writeInt(values.length);
        for (final float value : values)
            writeFloat(value);
    }

    @Override
    public void writeDoubleArray(double[] values) {
        writeInt(values.length);
        for (final double value : values)
            writeDouble(value);
    }
}
