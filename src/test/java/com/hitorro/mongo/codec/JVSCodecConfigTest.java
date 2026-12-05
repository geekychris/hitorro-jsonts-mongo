package com.hitorro.mongo.codec;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JVSCodecConfigTest {
    @Test
    void defaultConfigValues() {
        JVSCodecConfig c = JVSCodecConfig.defaultConfig();
        assertFalse(c.shouldMapIdField());
        assertEquals("id.id", c.getJvsIdField());
        assertFalse(c.shouldConvertToObjectId());
        assertTrue(c.shouldPreserveObjectIdAsString());
        assertTrue(c.shouldPreserveDateAsTimestamp());
        assertTrue(c.shouldPreserveBinaryAsBase64());
        assertTrue(c.shouldDetectBsonTypes());
    }

    @Test
    void jvsStandardConfigMapsId() {
        JVSCodecConfig c = JVSCodecConfig.jvsStandardConfig();
        assertTrue(c.shouldMapIdField());
        assertEquals("id.id", c.getJvsIdField());
        assertFalse(c.shouldConvertToObjectId());
    }

    @Test
    void builderSettersAreReflectedInGetters() {
        JVSCodecConfig c = JVSCodecConfig.builder()
                .mapIdField(true).jvsIdField("id.did").convertToObjectId(true)
                .preserveObjectIdAsString(false).preserveDateAsTimestamp(false)
                .preserveBinaryAsBase64(false).detectBsonTypes(false).build();
        assertTrue(c.shouldMapIdField());
        assertEquals("id.did", c.getJvsIdField());
        assertTrue(c.shouldConvertToObjectId());
        assertFalse(c.shouldPreserveObjectIdAsString());
        assertFalse(c.shouldPreserveDateAsTimestamp());
        assertFalse(c.shouldPreserveBinaryAsBase64());
        assertFalse(c.shouldDetectBsonTypes());
    }
}
