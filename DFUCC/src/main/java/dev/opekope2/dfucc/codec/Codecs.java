package dev.opekope2.dfucc.codec;

import com.google.common.base.Suppliers;
import com.mojang.serialization.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Registry of typed codec types.
 */
public class Codecs implements Keyable {
    /**
     * Empty codec type registry.
     * <p>
     * This registry does not support registering any codec type.
     */
    public static final Codecs EMPTY = new Codecs() {
        @Override
        public void register(String key, TypedCodec.Type<?> type) {
            throw new UnsupportedOperationException("Empty codecs cannot be registered");
        }
    };

    /**
     * Standard codecs provided by DFUCC.
     * <p>
     * This registry does not support registering additional codec types, it only acts as a base for other codec registries.
     *
     * @see #Codecs(Codecs)
     */
    public static final Codecs STANDARD = new Codecs() {
        {
            super.register("nothing", TypedCodec.Type.NOTHING);
        }

        @Override
        public void register(String key, TypedCodec.Type<?> type) {
            throw new UnsupportedOperationException("Standard codecs cannot be registered");
        }
    };

    /**
     * The global codec type registry.
     */
    public static final Codecs GLOBAL = new Codecs(STANDARD);

    private final Map<String, Entry<?>> keyToEntry = new HashMap<>();
    private final Map<TypedCodec.Type<?>, Entry<?>> typeToEntry = new HashMap<>();

    /**
     * Gets a codec for the keys in this registry.
     */
    @Getter
    private final Codec<String> keyCodec = Codec.STRING.validate(
            key -> keyToEntry.containsKey(key)
                    ? DataResult.success(key)
                    : DataResult.error(() -> "No codec for key: " + key));

    /**
     * Gets a codec for the values in this registry.
     */
    @Getter
    private final Codec<TypedCodec.Type<?>> valueCodec = keyCodec.flatComapMap(
            key -> keyToEntry.get(key).wrapped, // keyCodec ensures that entries.containsKey(key)
            type -> typeToEntry.containsKey(type)
                    ? DataResult.success(typeToEntry.get(type).key)
                    : DataResult.error(() -> "Codec type not registered: " + type)
    );

    /**
     * Gets a codec for {@link TypedCodec TypedCodecs} whose types are registered in this registry.
     */
    @Getter
    private final Codec<TypedCodec<?>> typedCodec = valueCodec.dispatch(TypedCodec::getType, type -> type.getCodec(this));

    /**
     * Gets a codec for {@link Codec} (because this is literally what this library is called;
     * only works with {@link TypedCodec TypedCodecs} whose types are registered in this registry tho).
     *
     * @see #getTypedCodec()
     */
    @Getter
    private final Codec<Codec<?>> codec = typedCodec.flatComapMap(
            Function.identity(),
            codec -> codec instanceof TypedCodec<?> typed
                    ? DataResult.success(typed)
                    : DataResult.error(() -> "Not a typed codec: "));

    /**
     * Creates an empty codec type registry.
     */
    public Codecs() {
    }

    /**
     * Creates a new codec type registry and {@link #register(String, TypedCodec.Type) registers} all entries from {@code codecs}.
     */
    public Codecs(Codecs codecs) {
        codecs.keyToEntry.forEach(this::register);
    }

    /**
     * {@return the number of entries in this registry}
     */
    public int size() {
        return keyToEntry.size();
    }

    /**
     * {@return if this registry contains no entries}
     */
    public boolean isEmpty() {
        return keyToEntry.isEmpty();
    }

    @Override
    public <T> Stream<T> keys(DynamicOps<T> ops) {
        return keyToEntry.keySet().stream().map(ops::createString);
    }

    /**
     * {@return the keys registered in this registry}
     */
    public Set<String> keys() {
        return keyToEntry.keySet();
    }

    /**
     * {@return if the given key is registered in this registry}
     */
    public boolean contains(String key) {
        return keyToEntry.containsKey(key);
    }

    /**
     * {@return if the given codec type is registered in this registry}
     */
    public boolean contains(TypedCodec.Type<?> type) {
        return typeToEntry.containsKey(type);
    }

    /**
     * Gets the codec type associated with the given key in this registry or {@code null}, if it's not registered.
     */
    public TypedCodec.Type<?> get(String key) {
        return keyToEntry.get(key).wrapped;
    }

    /**
     * Registers a codec type into this registry.
     *
     * @throws IllegalArgumentException if the key or the codec type is already registered in this registry
     */
    public void register(String key, TypedCodec.Type<?> type) {
        synchronized (keyToEntry) {
            if (keyToEntry.containsKey(key)) throw new IllegalArgumentException("Key is already registered: " + key);
            if (typeToEntry.containsKey(type))
                throw new IllegalArgumentException("Codec type is already registered: " + type);

            var entry = new Entry<>(key, type);
            keyToEntry.put(key, entry);
            typeToEntry.put(type, entry);
        }
    }

    @EqualsAndHashCode
    @ToString
    private final class Entry<T extends TypedCodec<?>> implements TypedCodec.Type<T> {
        private final String key;
        private final TypedCodec.Type<T> wrapped;
        @EqualsAndHashCode.Exclude
        private final Supplier<MapCodec<T>> codec;

        private Entry(String key, TypedCodec.Type<T> wrapped) {
            if (wrapped instanceof Entry<T> e) wrapped = e.wrapped;
            this.key = key;
            this.wrapped = wrapped;
            this.codec = Suppliers.memoize(() -> this.wrapped.getCodec(Codecs.this));
        }

        @Override
        public MapCodec<T> getCodec(Codecs codecs) {
            return codecs == Codecs.this ? codec.get() : wrapped.getCodec(codecs);
        }
    }
}
