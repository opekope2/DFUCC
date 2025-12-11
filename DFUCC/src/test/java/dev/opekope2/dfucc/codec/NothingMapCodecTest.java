package dev.opekope2.dfucc.codec;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapLike;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NothingMapCodecTest {
    @Test
    void NothingMapCodec_keys_isEmpty() {
        var codec = NothingMapCodec.INSTANCE;

        var keys = codec.keys(JavaOps.INSTANCE);

        assertTrue(keys.findAny().isEmpty());
    }

    @Test
    void NothingMapCodec_decode_isError() {
        var codecs = Codecs.STANDARD;
        var codec = NothingMapCodec.TYPE.getCodec(codecs);
        var ops = JsonOps.INSTANCE;
        var input = MapLike.forMap(Map.of(), ops);

        var decoded = codec.decode(ops, input);

        assertTrue(decoded.isError());
    }

    @Test
    void NothingMapCodec_encode_isError() {
        var instance = TypedCodec.unit(Codec.EMPTY.codec());
        var codec = NothingMapCodec.TYPE.getCodec(Codecs.STANDARD);
        var ops = JsonOps.INSTANCE;

        var encoded = codec.encode(instance, ops, ops.mapBuilder()).build(ops.empty());

        assertTrue(encoded.isError());
    }
}
