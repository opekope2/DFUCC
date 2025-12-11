package dev.opekope2.dfucc.codec;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JavaOps;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CodecsTest {
    @Test
    void Codecs_Empty_isEmpty() {
        var codecs = Codecs.EMPTY;

        var isEmpty = codecs.isEmpty();

        assertTrue(isEmpty);
    }

    @Test
    void Codecs_Empty_cannotRegister() {
        var codecs = Codecs.EMPTY;
        var type = TypedCodec.unit(Codec.EMPTY.codec()).getType();

        Executable register = () -> codecs.register("unit", type);

        assertThrows(UnsupportedOperationException.class, register);
    }

    @Test
    void Codecs_Standard_cannotRegister() {
        var codecs = Codecs.STANDARD;
        var type = TypedCodec.unit(Codec.EMPTY.codec()).getType();

        Executable register = () -> codecs.register("unit", type);

        assertThrows(UnsupportedOperationException.class, register);
    }

    @Test
    void Codecs_register_isSuccessful() {
        var codecs = new Codecs();
        var key = "unit";
        var type = TypedCodec.unit(Codec.EMPTY.codec()).getType();

        codecs.register(key, type);

        assertTrue(codecs.contains(key));
        assertTrue(codecs.contains(type));
        assertEquals(type, codecs.get(key));
    }

    @Test
    void Codecs_size_isCorrect() {
        var codecs = new Codecs();
        var key1 = "type1";
        var key2 = "type2";
        var type1 = TypedCodec.unit(Codec.INT).getType();
        var type2 = TypedCodec.unit(Codec.STRING).getType();

        codecs.register(key1, type1);
        codecs.register(key2, type2);

        assertFalse(codecs.isEmpty());
        assertEquals(2, codecs.size());
    }

    @Test
    void Codecs_keys_areCorrect() {
        var codecs = new Codecs();
        var key1 = "type1";
        var key2 = "type2";
        var expectedKeys = Set.of(key1, key2);
        var type1 = TypedCodec.unit(Codec.INT).getType();
        var type2 = TypedCodec.unit(Codec.STRING).getType();

        codecs.register(key1, type1);
        codecs.register(key2, type2);
        var keys = codecs.keys(JavaOps.INSTANCE).toList();
        var keySet = Set.copyOf(keys);

        assertTrue(codecs.keys().containsAll(expectedKeys));
        assertEquals(2, keys.size());
        assertEquals(expectedKeys, keySet);
    }

    @Test
    void Codecs_register_cannotRegisterDuplicates() {
        var codecs = new Codecs();
        var key1 = "type1";
        var key2 = "type2";
        var type1 = TypedCodec.unit(Codec.INT).getType();
        var type2 = TypedCodec.unit(Codec.STRING).getType();

        Executable register11 = () -> codecs.register(key1, type1);
        Executable register12 = () -> codecs.register(key1, type2);
        Executable register21 = () -> codecs.register(key2, type1);
        Executable register22 = () -> codecs.register(key2, type2);

        assertDoesNotThrow(register11);
        assertThrows(IllegalArgumentException.class, register12);
        assertThrows(IllegalArgumentException.class, register21);
        assertDoesNotThrow(register22);
    }
}
