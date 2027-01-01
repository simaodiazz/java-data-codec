package com.github.simaodiazz.jdc.benchmark;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.github.simaodiazz.jdc.core.ObjectMapper;
import com.github.simaodiazz.jdc.core.ObjectMapperFactory;
import com.google.gson.Gson;
import org.openjdk.jmh.annotations.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class SerializationBenchmark {

    private final ObjectMapper jdc = ObjectMapperFactory.create();
    private final Gson gson = new Gson();
    private final JsonMapper jackson = new JsonMapper();
    private final Kryo kryo = new Kryo();

    private User user;
    private byte[] jdcBytes, gsonBytes, jacksonBytes, kryoBytes, javaBytes;

    @Setup
    public void setup() throws IOException {
        kryo.setRegistrationRequired(false);
        user = User.sample();
        jdcBytes = jdcEncode();
        gsonBytes = gsonEncode();
        jacksonBytes = jacksonEncode();
        kryoBytes = kryoEncode();
        javaBytes = javaEncode();
        System.out.printf("%nbytes: jdc=%d gson=%d jackson=%d kryo=%d java=%d%n",
                jdcBytes.length, gsonBytes.length, jacksonBytes.length, kryoBytes.length, javaBytes.length);
    }

    @Benchmark
    public byte[] jdcEncode() {
        return jdc.encode(user);
    }

    @Benchmark
    public User jdcDecode() {
        return jdc.decode(User.class, jdcBytes);
    }

    @Benchmark
    public byte[] gsonEncode() {
        return gson.toJson(user).getBytes(StandardCharsets.UTF_8);
    }

    @Benchmark
    public User gsonDecode() {
        return gson.fromJson(new String(gsonBytes, StandardCharsets.UTF_8), User.class);
    }

    @Benchmark
    public byte[] jacksonEncode() throws IOException {
        return jackson.writeValueAsBytes(user);
    }

    @Benchmark
    public User jacksonDecode() throws IOException {
        return jackson.readValue(jacksonBytes, User.class);
    }

    @Benchmark
    public byte[] kryoEncode() {
        final Output output = new Output(64, -1);
        kryo.writeObject(output, user);
        return output.toBytes();
    }

    @Benchmark
    public User kryoDecode() {
        return kryo.readObject(new Input(kryoBytes), User.class);
    }

    @Benchmark
    public byte[] javaEncode() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(64);
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(user);
        }
        return bytes.toByteArray();
    }

    @Benchmark
    public User javaDecode() throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(javaBytes))) {
            return (User) input.readObject();
        }
    }
}