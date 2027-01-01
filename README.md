# java-data-codec

Lightweight reflection-based binary serialization library for Java objects.

## Modules

| Module | Contents |
|---|---|
| `jdc-core` | `ObjectMapper`, codecs, resolvers and byte streams |
| `jdc-collection` | Support for collection fields |
| `jdc-benchmark` | Benchmarks (not written yet) |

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

