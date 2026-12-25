package com.github.simaodiazz.jdc.core;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

public final class DataOutputStreamImpl extends DataOutputStream {

    private final byte[] scratch = new byte[Long.BYTES];

    public DataOutputStreamImpl(OutputStream stream) {
        super(stream);
    }

    @Override
    public void writeBoolean(boolean val) {
        writeByte(val ? (byte) 1 : 0);
    }

    @Override
    public void writeChar(char val) {
        writeByte((byte) val);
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
}
