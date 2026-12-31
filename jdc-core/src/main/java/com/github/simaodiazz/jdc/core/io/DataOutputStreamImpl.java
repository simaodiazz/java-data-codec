package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.ApiStatus;

final class DataOutputStreamImpl extends DataOutputStream {

    private final byte[] scratch = new byte[Long.BYTES];

    DataOutputStreamImpl(OutputStream stream) {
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
        VarHandles.SHORT.set(scratch, 0, val);
        stream.writeBytes(scratch, 0, Short.BYTES);
    }

    @Override
    public void writeInt(int val) {
        VarHandles.INT.set(scratch, 0, val);
        stream.writeBytes(scratch, 0, Integer.BYTES);
    }

    @Override
    public void writeLong(long val) {
        VarHandles.LONG.set(scratch, 0, val);
        stream.writeBytes(scratch, 0, Long.BYTES);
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
