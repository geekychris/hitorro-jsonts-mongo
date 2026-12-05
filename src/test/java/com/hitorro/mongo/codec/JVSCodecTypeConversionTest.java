package com.hitorro.mongo.codec;

import com.hitorro.jsontypesystem.JVS;
import org.bson.*;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class JVSCodecTypeConversionTest {
    private static final ObjectMapper OM = com.hitorro.util.json.JsonMappers.json();

    private static JsonNode decode(JVSCodecConfig cfg, BsonDocument d) {
        return new JVSCodec(cfg).decode(new BsonDocumentReader(d), DecoderContext.builder().build()).getJsonNode();
    }

    @Test
    void scalarsDecodeToMatchingJsonTypes() {
        BsonDocument d = new BsonDocument().append("i", new BsonInt32(5)).append("l", new BsonInt64(1L << 40))
                .append("d", new BsonDouble(2.5)).append("b", BsonBoolean.TRUE).append("s", new BsonString("x"))
                .append("n", new BsonNull());
        JsonNode n = decode(JVSCodecConfig.defaultConfig(), d);
        assertTrue(n.get("i").isInt());
        assertEquals(5, n.get("i").asInt());
        assertTrue(n.get("l").isLong());
        assertEquals(1L << 40, n.get("l").asLong());
        assertTrue(n.get("d").isDouble());
        assertEquals(2.5, n.get("d").asDouble());
        assertTrue(n.get("b").asBoolean());
        assertEquals("x", n.get("s").asText());
        assertTrue(n.get("n").isNull());
    }

    @Test
    void objectIdHonoursPreserveAsStringFlag() {
        ObjectId oid = new ObjectId("5f43a1b2c3d4e5f6a7b8c9d0");
        BsonDocument d = new BsonDocument("o", new BsonObjectId(oid));
        JsonNode asString = decode(JVSCodecConfig.builder().preserveObjectIdAsString(true).build(), d);
        assertEquals(oid.toHexString(), asString.get("o").asText());
        JsonNode asObj = decode(JVSCodecConfig.builder().preserveObjectIdAsString(false).build(), d);
        assertEquals(oid.toHexString(), asObj.get("o").get("$oid").asText());
    }

    @Test
    void dateHonoursTimestampFlag() {
        BsonDocument d = new BsonDocument("t", new BsonDateTime(1700000000123L));
        JsonNode ts = decode(JVSCodecConfig.builder().preserveDateAsTimestamp(true).build(), d);
        assertEquals(1700000000123L, ts.get("t").asLong());
        JsonNode str = decode(JVSCodecConfig.builder().preserveDateAsTimestamp(false).build(), d);
        assertTrue(str.get("t").isString());
    }

    @Test
    void binaryHonoursBase64Flag() {
        byte[] bytes = {0, 1, (byte) 255};
        BsonDocument d = new BsonDocument("b", new BsonBinary(bytes));
        JsonNode b64 = decode(JVSCodecConfig.builder().preserveBinaryAsBase64(true).build(), d);
        assertEquals(java.util.Base64.getEncoder().encodeToString(bytes), b64.get("b").asText());
        JsonNode obj = decode(JVSCodecConfig.builder().preserveBinaryAsBase64(false).build(), d);
        assertTrue(obj.get("b").isObject());
        assertEquals(java.util.Base64.getEncoder().encodeToString(bytes), obj.get("b").get("$binary").asText());
    }

    @Test
    void nestedDocumentsAndArraysRoundTrip() throws Exception {
        JVSCodec codec = new JVSCodec();
        JVS in = new JVS(OM.readTree("{\"a\":{\"b\":[1,\"x\",{\"c\":true}]},\"n\":null}"));
        BsonDocument d = new BsonDocument();
        codec.encode(new BsonDocumentWriter(d), in, EncoderContext.builder().build());
        assertEquals(new BsonArray(Arrays.asList(new BsonInt32(1), new BsonString("x"),
                new BsonDocument("c", BsonBoolean.TRUE))), d.getDocument("a").getArray("b"));
        JsonNode out = codec.decode(new BsonDocumentReader(d), DecoderContext.builder().build()).getJsonNode();
        assertEquals(in.getJsonNode(), out);
    }

    @Test
    void hexStringsBecomeObjectIdOnlyWhenDetectionEnabled() throws Exception {
        String hex = "5f43a1b2c3d4e5f6a7b8c9d0";
        String json = "{\"h\":\"" + hex + "\"}";
        BsonDocument on = new BsonDocument();
        new JVSCodec(JVSCodecConfig.builder().detectBsonTypes(true).build())
                .encode(new BsonDocumentWriter(on), new JVS(OM.readTree(json)), EncoderContext.builder().build());
        assertEquals(new BsonObjectId(new ObjectId(hex)), on.get("h"));
        BsonDocument off = new BsonDocument();
        new JVSCodec(JVSCodecConfig.builder().detectBsonTypes(false).build())
                .encode(new BsonDocumentWriter(off), new JVS(OM.readTree(json)), EncoderContext.builder().build());
        assertEquals(new BsonString(hex), off.get("h"));
    }
}
