package dev.opekope2.dfucc.codec;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A {@link Codec} that itself can also be encoded and decoded.
 */
public interface TypedCodec<A> extends Codec<A> {
    /**
     * Gets the codec type used to encode and decode this codec instance.
     */
    Type<?> getType();

    /**
     * Creates a {@link TypedCodec} that delegates encode and decode to the given codec.
     * Type {@link #getType() type} of the returned {@link TypedCodec} is created using a {@link MapCodec#unit(Object) unit MapCodec} of itself.
     *
     * @param delegate The codec to wrap with {@link TypedCodec}
     * @return {@code delegate} itself if it is a {@link TypedCodec}, or a new {@link TypedCodec} instance otherwise
     */
    static <A> TypedCodec<A> unit(Codec<A> delegate) {
        return delegate instanceof TypedCodec<A> typedCodec ? typedCodec : new TypedCodec<>() {
            private final Supplier<Type<?>> type = Suppliers.memoize(() -> Type.of(MapCodec.unit(this)));

            @Override
            public Type<?> getType() {
                return type.get();
            }

            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return delegate.decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return delegate.encode(input, ops, prefix);
            }

            @Override
            public String toString() {
                return delegate.toString();
            }
        };
    }

    /**
     * A codec type that can create a {@link MapCodec} for a {@link TypedCodec}.
     *
     * @param <T> The type of the codec to encode and decode
     */
    interface Type<T extends TypedCodec<?>> {
        /**
         * A codec type that cannot be encoded or decoded.
         */
        Type<TypedCodec<?>> NOTHING = NothingMapCodec.TYPE;

        /**
         * Gets a {@link MapCodec} of {@link T} for a codec type registry.
         */
        MapCodec<T> getCodec(Codecs codecs);

        /**
         * Creates a new codec type, whose codec is registry-independent.
         *
         * @param codec The codec to return in {@link #getCodec(Codecs)}
         * @param <T>   The type of the codec to encode and decode
         */
        static <T extends TypedCodec<?>> Type<T> of(MapCodec<T> codec) {
            return create(codec.toString(), $ -> codec);
        }

        /**
         * Creates a new codec type.
         *
         * @param name        The type name (used in {@code toString})
         * @param codecGetter The implementation of {@link #getCodec(Codecs)}
         * @param <T>         The type of the codec to encode and decode
         */
        static <T extends TypedCodec<?>> Type<T> create(String name, Function<Codecs, MapCodec<T>> codecGetter) {
            return new Type<>() {
                @Override
                public MapCodec<T> getCodec(Codecs codecs) {
                    return codecGetter.apply(codecs);
                }

                @Override
                public String toString() {
                    return "Type[" + name + "]";
                }
            };
        }
    }
}
