package com.executablesignaturefinder.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class SignatureTest {

    private Signature signature;

    @BeforeEach
    void setUp() {
        signature = new Signature("Test", new byte[]{0x00, 0x01});
    }

    @Test
    void constructor_withValidParameters_createsSignature() {
        Signature sig = new Signature("Windows PE", new byte[]{0x4D, 0x5A});

        assertEquals("Windows PE", sig.getName());
        assertArrayEquals(new byte[]{0x4D, 0x5A}, sig.getPattern());
        assertEquals(0, sig.getOffset());
    }

    @Test
    void constructor_withValidParametersAndOffset_createsSignature() {
        Signature sig = new Signature("Test", new byte[]{0x00, 0x01}, 10);

        assertEquals("Test", sig.getName());
        assertArrayEquals(new byte[]{0x00, 0x01}, sig.getPattern());
        assertEquals(10, sig.getOffset());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    void constructor_withEmptyName_throwsIllegalArgumentException(String emptyName) {
        assertThrows(IllegalArgumentException.class, () ->
                new Signature(emptyName, new byte[]{0x00}));
    }

    @Test
    void constructor_withNullName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Signature(null, new byte[]{0x00}));
    }

    @Test
    void constructor_withNullPattern_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Signature("Test", null));
    }

    @Test
    void constructor_withEmptyPattern_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Signature("Test", new byte[]{}));
    }

    @Test
    void constructor_withNegativeOffset_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Signature("Test", new byte[]{0x00}, -1));
    }

    @Test
    void setters_withValidParameters_updateValues() {
        signature.setName("Updated Name");
        signature.setPattern(new byte[]{0x01, 0x02, 0x03});
        signature.setOffset(5);

        assertEquals("Updated Name", signature.getName());
        assertArrayEquals(new byte[]{0x01, 0x02, 0x03}, signature.getPattern());
        assertEquals(5, signature.getOffset());
    }

    @Test
    void getPattern_returnsCopyOfPattern() {
        byte[] originalPattern = signature.getPattern();
        originalPattern[0] = (byte) 0xFF; // Изменяем копию

        assertNotEquals((byte) 0xFF, signature.getPattern()[0]);
    }

    @Test
    void equals_withSameValues_returnsTrue() {
        Signature sig1 = new Signature("Test", new byte[]{0x00, 0x01});
        Signature sig2 = new Signature("Test", new byte[]{0x00, 0x01});

        assertEquals(sig1, sig2);
        assertEquals(sig1.hashCode(), sig2.hashCode());
    }

    @Test
    void equals_withDifferentNames_returnsFalse() {
        Signature sig1 = new Signature("Test1", new byte[]{0x00, 0x01});
        Signature sig2 = new Signature("Test2", new byte[]{0x00, 0x01});

        assertNotEquals(sig1, sig2);
    }

    @Test
    void equals_withDifferentPatterns_returnsFalse() {
        Signature sig1 = new Signature("Test", new byte[]{0x00, 0x01});
        Signature sig2 = new Signature("Test", new byte[]{0x01, 0x00});

        assertNotEquals(sig1, sig2);
    }

    @Test
    void equals_withDifferentOffsets_returnsFalse() {
        Signature sig1 = new Signature("Test", new byte[]{0x00, 0x01}, 0);
        Signature sig2 = new Signature("Test", new byte[]{0x00, 0x01}, 1);

        assertNotEquals(sig1, sig2);
    }

    @Test
    void toString_returnsFormattedString() {
        Signature sig = new Signature("PE", new byte[]{0x4D, 0x5A});
        String expected = "PE (4D 5A)";

        assertEquals(expected, sig.toString());
    }
}