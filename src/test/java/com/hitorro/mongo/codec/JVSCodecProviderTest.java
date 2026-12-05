package com.hitorro.mongo.codec;

import com.hitorro.jsontypesystem.JVS;
import com.mongodb.MongoClientSettings;
import org.bson.codecs.Codec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JVSCodecProviderTest {
    @Test
    void providesCodecForJvsOnly() {
        JVSCodecProvider p = new JVSCodecProvider();
        Codec<JVS> c = p.get(JVS.class, MongoClientSettings.getDefaultCodecRegistry());
        assertInstanceOf(JVSCodec.class, c);
        assertEquals(JVS.class, c.getEncoderClass());
        assertNull(p.get(String.class, MongoClientSettings.getDefaultCodecRegistry()));
    }

    @Test
    void providerWithConfigStillProvidesCodec() {
        JVSCodecProvider p = new JVSCodecProvider(JVSCodecConfig.jvsStandardConfig());
        assertNotNull(p.get(JVS.class, MongoClientSettings.getDefaultCodecRegistry()));
    }
}
