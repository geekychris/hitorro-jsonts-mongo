package com.hitorro.mongo.codec;

import com.hitorro.jsontypesystem.JVS;
import org.bson.*;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class JVSCodecIdMappingUnitTest {
    private static final ObjectMapper OM = com.hitorro.util.json.JsonMappers.json();

    private static BsonDocument encode(JVSCodecConfig cfg, String json) throws Exception {
        BsonDocument d = new BsonDocument();
        new JVSCodec(cfg).encode(new BsonDocumentWriter(d), new JVS(OM.readTree(json)), EncoderContext.builder().build());
        return d;
    }

    private static JVS decode(JVSCodecConfig cfg, BsonDocument d) {
        return new JVSCodec(cfg).decode(new BsonDocumentReader(d), DecoderContext.builder().build());
    }

    @Test
    void standardConfigEncodesIdIdAsUnderscoreId() throws Exception {
        BsonDocument d = encode(JVSCodecConfig.jvsStandardConfig(), "{\"id\":{\"id\":\"abc\"},\"n\":1}");
        assertEquals(new BsonString("abc"), d.get("_id"));
        assertEquals(new BsonInt32(1), d.get("n"));
    }

    @Test
    void standardConfigDecodesUnderscoreIdIntoIdId() {
        JVS j = decode(JVSCodecConfig.jvsStandardConfig(),
                new BsonDocument("_id", new BsonString("abc")).append("n", new BsonInt32(1)));
        assertEquals("abc", j.getJsonNode().get("id").get("id").asText());
        assertNull(j.getJsonNode().get("_id"));
    }

    @Test
    void defaultConfigKeepsUnderscoreId() throws Exception {
        BsonDocument d = encode(JVSCodecConfig.defaultConfig(), "{\"_id\":\"k\",\"n\":1}");
        assertEquals(new BsonString("k"), d.get("_id"));
        JVS j = decode(JVSCodecConfig.defaultConfig(), d);
        assertEquals("k", j.getJsonNode().get("_id").asText());
        assertNull(j.getJsonNode().get("id"));
    }
}
