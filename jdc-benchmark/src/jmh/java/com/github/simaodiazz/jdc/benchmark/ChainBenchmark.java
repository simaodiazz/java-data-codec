package com.github.simaodiazz.jdc.benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class ChainBenchmark {

    @Param({"jdc", "kryo", "jackson", "gson", "java"})
    public String library;

    // Kept under 1000: Jackson refuses deeper documents by default.
    @Param({"100", "900"})
    public int length;

    private Serializer serializer;
    private Node value;
    private byte[] bytes;

    @Setup
    public void setup() throws Exception {
        serializer = Serializer.of(library);
        value = Node.chain(length);
        bytes = Serializer.verified(serializer, value);
    }

    @Benchmark
    public byte[] encode() throws Exception {
        return serializer.encode(value);
    }

    @Benchmark
    public Node decode() throws Exception {
        return serializer.decode(bytes, Node.class);
    }
}
