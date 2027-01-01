package com.github.simaodiazz.jdc.core.io;

final class DataOutputStreamImpl extends DataOutputStream {

    private final byte[] scratch = new byte[Long.BYTES];
    private final byte[] byteScratch = new byte[Byte.BYTES];
    private final byte[] shortScratch = new byte[Short.BYTES];
    private final byte[] intScratch = new byte[Integer.BYTES];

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
    public void writeBoolean(int at, boolean val) {
        byteScratch[0] = val ? (byte) 1 : 0;
        stream.writeBytes(at, byteScratch);
    }

    @Override
    public void writeChar(int at, char val) {
        writeShort(at, (short) val);
    }

    @Override
    public void writeShort(int at, short val) {
        VarHandles.SHORT.set(shortScratch, 0, val);
        stream.writeBytes(at, shortScratch);
    }

    @Override
    public void writeInt(int at, int val) {
        VarHandles.INT.set(intScratch, 0, val);
        stream.writeBytes(at, intScratch);
    }

    @Override
    public void writeLong(int at, long val) {
        VarHandles.LONG.set(scratch, 0, val);
        stream.writeBytes(at, scratch);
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
