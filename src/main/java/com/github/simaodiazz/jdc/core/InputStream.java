package com.github.simaodiazz.jdc.core;

public interface InputStream extends Stream {

    byte readByte();

    byte [] readBytes(int n);

    byte [] readBytes(int offset, int n);

    byte [] readAllBytes();

}
