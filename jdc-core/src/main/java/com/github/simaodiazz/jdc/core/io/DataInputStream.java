package com.github.simaodiazz.jdc.core.io;

public abstract class DataInputStream implements InputStream {

    public static DataInputStream of(ByteArrayInputStream stream) {
        return new DataInputStreamImpl(stream);
    }

    protected final ByteArrayInputStream stream;

    public DataInputStream(ByteArrayInputStream stream) {
        this.stream = stream;
    }

    public abstract boolean readBoolean();
    public abstract char readChar();
    public abstract short readShort();
    public abstract int readInt();
    public abstract int readVarInt();
    public abstract long readLong();
    public abstract long readVarLong();
    public abstract float readFloat();
    public abstract double readDouble();

    /** O inverso de DataOutputStream#writeLength: devolve -1 para null. */
    public int readLength() {
        return readVarInt() - 1;
    }

    public abstract byte[] readByteArray();
    public abstract boolean[] readBooleanArray();
    public abstract char[] readCharArray();
    public abstract short[] readShortArray();
    public abstract int[] readIntArray();
    public abstract int[] readVarIntArray();
    public abstract long[] readLongArray();
    public abstract long[] readVarLongArray();
    public abstract float[] readFloatArray();
    public abstract double[] readDoubleArray();

    @Override
    public byte readByte() {
        return stream.readByte();
    }

    @Override
    public byte[] readBytes(int n) {
        return stream.readBytes(n);
    }

    @Override
    public byte[] readBytes(int offset, int n) {
        return stream.readBytes(offset, n);
    }

    @Override
    public byte[] readAllBytes() {
        return stream.readAllBytes();
    }

    @Override
    public int available() {
        return stream.available();
    }
}
