package dev.opekope2.dfucc.codec;

import com.mojang.serialization.*;

import java.util.stream.Stream;

class NothingMapCodec extends MapCodec<TypedCodec<?>> {
    public static final NothingMapCodec INSTANCE = new NothingMapCodec();
    public static final TypedCodec.Type<TypedCodec<?>> TYPE = TypedCodec.Type.of(INSTANCE);

    private NothingMapCodec() {
    }

    @Override
    public <T> Stream<T> keys(DynamicOps<T> ops) {
        return Stream.empty();
    }

    @Override
    public <T> DataResult<TypedCodec<?>> decode(DynamicOps<T> ops, MapLike<T> input) {
        return DataResult.error(() -> "Cannot decode Nothing");
    }

    @Override
    public <T> RecordBuilder<T> encode(TypedCodec<?> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
        return prefix.withErrorsFrom(DataResult.error(() -> "Cannot encode Nothing"));
    }

    @Override
    public String toString() {
        return "Nothing";
    }
}
