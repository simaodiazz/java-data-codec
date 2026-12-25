package com.github.simaodiazz.jdc.core;

public final class DataInputStreamImpl extends DataInputStream {

    public DataInputStreamImpl(InputStream stream) {
        super(stream);
    }

    @Override
    public boolean readBoolean() {
        return stream.readByte() != 0;
    }

    @Override
    public char readChar() {
        return (char) stream.readByte();
    }

    @Override
    public short readShort() {
        final byte [] bytes = readBytes(Short.BYTES);
        return (short) VarHandles.SHORT.get(bytes, 0);
    }

    @Override
    public int readInt() {
        final byte [] bytes = readBytes(Integer.BYTES);
        return (int) VarHandles.INT.get(bytes, 0);
    }

    @Override
    public long readLong() {
        final byte [] bytes = readBytes(Long.BYTES);
        return (long) VarHandles.LONG.get(bytes, 0);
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
}
