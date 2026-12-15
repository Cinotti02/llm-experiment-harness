package it.unifi.tesi.cinotti.harness.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.node.ObjectNode;

import it.unifi.tesi.cinotti.harness.validation.StrictJsonParser.ErrorCode;
import it.unifi.tesi.cinotti.harness.validation.StrictJsonParser.RejectedJsonException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrictJsonParserTest {

    @Test
    void shouldPreserveTheOriginalJsonTypes() {
        ObjectNode object = StrictJsonParser.parseObject(
                " \t\r\n{\"answer\":\"12\",\"number\":12,\"flag\":true,"
                        + "\"empty\":null,\"list\":[],\"nested\":{}}\n"
        );

        assertTrue(object.get("answer").isString());
        assertEquals("12", object.get("answer").stringValue());
        assertTrue(object.get("number").isIntegralNumber());
        assertTrue(object.get("flag").isBoolean());
        assertTrue(object.get("empty").isNull());
        assertTrue(object.get("list").isArray());
        assertTrue(object.get("nested").isObject());
    }

    @Test
    void shouldAllowTheSameKeyInDifferentObjects() {
        ObjectNode object = StrictJsonParser.parseObject(
                "{\"answer\":\"outer\",\"items\":[{\"answer\":\"inner\"},{\"answer\":\"other\"}]}"
        );

        assertEquals("outer", object.get("answer").stringValue());
        assertEquals("inner", object.get("items").get(0).get("answer").stringValue());
        assertEquals("other", object.get("items").get(1).get("answer").stringValue());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"answer\":\"12\",\"answer\":\"24/2\"}",
            "{\"answer\":\"12\",\"\\u0061nswer\":\"24/2\"}",
            "{\"items\":[{\"answer\":1,\"answer\":2}]}"
    })
    void shouldReportDuplicateKeys(String rawOutput) {
        assertRejected(rawOutput, ErrorCode.DUPLICATE_KEY);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{} {}", "{} []", "{} true", "{} null", "{} 1", "{} \"other\""})
    void shouldRejectTrailingTokens(String rawOutput) {
        assertRejected(rawOutput, ErrorCode.TRAILING_TOKEN);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{/* comment */\"answer\":\"12\"}",
            "{} // trailing comment",
            "# comment\n{}",
            "{'answer':'12'}",
            "{\"answer\":\"12\",}",
            "{\"items\":[1,]}",
            "{answer:\"12\"}",
            "{\"value\":NaN}",
            "{\"answer\":",
            "{} trailing text",
            "\u00a0{}",
            "{\"answer\":\"bad\\q\"}",
            "~~~json\n{}\n~~~"
    })
    void shouldRejectMalformedJson(String rawOutput) {
        assertRejected(rawOutput, ErrorCode.INVALID_JSON);
    }

    @ParameterizedTest
    @ValueSource(strings = {"[]", "\"answer\"", "12", "true", "null"})
    void shouldRejectNonObjectDocuments(String rawOutput) {
        assertRejected(rawOutput, ErrorCode.EXPECTED_OBJECT);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" \t\r\n"})
    void shouldRejectEmptyDocuments(String rawOutput) {
        assertRejected(rawOutput, ErrorCode.EMPTY_INPUT);
    }

    private static void assertRejected(String rawOutput, ErrorCode expectedCode) {
        RejectedJsonException exception = assertThrows(
                RejectedJsonException.class, () -> StrictJsonParser.parseObject(rawOutput)
        );

        assertEquals(expectedCode, exception.code());
    }
}
