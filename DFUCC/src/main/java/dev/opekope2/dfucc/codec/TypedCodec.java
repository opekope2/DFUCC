package dev.opekope2.dfucc.codec;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import java.util.function.Function;

/**
 * A {@link Codec} that itself can also be encoded and decoded.
 */
public interface TypedCodec<A> extends Codec<A> {
    /**
     * Gets the codec type used to encode and decode this codec instance.
     */
    Type<?> getType();

    /**
     * A codec type that can create a {@link MapCodec} for a {@link TypedCodec}.
     *
     * @param <T> The type of the codec to encode and decode
     */
    interface Type<T extends TypedCodec<?>> {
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
