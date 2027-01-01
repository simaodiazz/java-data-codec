# java-data-codec

Lightweight reflection-based binary serialization library for Java objects.

## Modules

| Module | Contents |
|---|---|
| `jdc-core` | `ObjectMapper`, codecs, resolvers and byte streams |
| `jdc-collection` | Support for collection fields |
| `jdc-benchmark` | JMH benchmarks against other libraries |

## Performance

![Benchmarks of jdc against Kryo, Jackson, Gson and Java serialization for a small object, a nested object and a linked chain](docs/benchmark.svg)

A short run (1 fork, 5 iterations of 1 s) on an Apple M4 with JDK 26, over three shapes: a small flat object, a nested object with lists and a map, and a linked chain of 900 nodes. Kryo is usually faster and always more compact; jdc encodes the chain faster than Kryo but allocates more memory. Gson and Jackson write JSON, which carries field names, so they are not a like-for-like comparison. Results will vary with the shape of your objects.

Run it yourself:

```bash
sh ./gradlew :jdc-benchmark:jmh
```

## Usage

```java
public class User {
    String name;
    int age;
}
```

```java
ObjectMapper mapper = ObjectMapperFactory.create();

byte[] bytes = mapper.encode(user);
User copy = mapper.decode(User.class, bytes);
```

## Configuration

```java
ObjectMapper mapper = ObjectMapperFactory.builder()
        .registry(() -> CodecRegistry.builder()
                .standards()
                .addCodec(UUID.class, uuidCodec)
                .build())
        .resolvers(resolvers -> resolvers.add(CollectionResolver::new))
        .stream(stream -> stream.initialCapacity(256))
        .build();
```

- `registry` replaces the default registry, so call `standards()` to keep the built-in codecs.
- `resolvers` added here are tried before the default ones.
- `CollectionResolver` comes from `jdc-collection`.

A custom codec is an encoder and a decoder:

```java
Codec<UUID> uuidCodec = Codec.of(
        (stream, value) -> {
            stream.writeLong(value.getMostSignificantBits());
            stream.writeLong(value.getLeastSignificantBits());
        },
        stream -> new UUID(stream.readLong(), stream.readLong()));
```

