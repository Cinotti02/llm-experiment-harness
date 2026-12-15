package it.unifi.tesi.cinotti.harness.validation;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

final class StrictJsonParser {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .disable(
                    JsonReadFeature.ALLOW_JAVA_COMMENTS,
                    JsonReadFeature.ALLOW_YAML_COMMENTS,
                    JsonReadFeature.ALLOW_SINGLE_QUOTES,
                    JsonReadFeature.ALLOW_TRAILING_COMMA
            )
            .build();

    private StrictJsonParser() {
    }

    static ObjectNode parseObject(String rawOutput) {
        if (rawOutput == null) {
            throw new RejectedJsonException(ErrorCode.EMPTY_INPUT);
        }

        try (JsonParser parser = MAPPER.createParser(rawOutput)) {
            JsonToken root = parser.nextToken();

            if (root == null) {
                throw new RejectedJsonException(ErrorCode.EMPTY_INPUT);
            }

            // Controlla i nomi prima che l'albero possa accorpare le chiavi duplicate.
            checkDocument(parser, root);

            if (root != JsonToken.START_OBJECT) {
                throw new RejectedJsonException(ErrorCode.EXPECTED_OBJECT);
            }

            return (ObjectNode) MAPPER.readTree(rawOutput);
        } catch (JacksonException exception) {
            throw new RejectedJsonException(ErrorCode.INVALID_JSON);
        }
    }

    private static void checkDocument(JsonParser parser, JsonToken root) {
        Deque<Set<String>> objectProperties = new ArrayDeque<>();
        int depth = 0;
        JsonToken token = root;

        do {
            switch (token) {
                case START_OBJECT -> {
                    depth++;
                    objectProperties.push(new HashSet<>());
                }
                case END_OBJECT -> {
                    depth--;
                    objectProperties.pop();
                }
                case START_ARRAY -> depth++;
                case END_ARRAY -> depth--;
                case PROPERTY_NAME -> {
                    if (!objectProperties.peek().add(parser.currentName())) {
                        throw new RejectedJsonException(ErrorCode.DUPLICATE_KEY);
                    }
                }
                case VALUE_STRING -> parser.finishToken();
                default -> {
                }
            }

            if (depth == 0) {
                break;
            }

            token = parser.nextToken();
        } while (token != null);

        if (depth != 0) {
            throw new RejectedJsonException(ErrorCode.INVALID_JSON);
        }

        if (parser.nextToken() != null) {
            throw new RejectedJsonException(ErrorCode.TRAILING_TOKEN);
        }
    }

    enum ErrorCode {
        EMPTY_INPUT,
        INVALID_JSON,
        TRAILING_TOKEN,
        EXPECTED_OBJECT,
        DUPLICATE_KEY
    }

    static final class RejectedJsonException extends RuntimeException {

        private final ErrorCode code;

        private RejectedJsonException(ErrorCode code) {
            super(code.name());
            this.code = code;
        }

        ErrorCode code() {
            return code;
        }
    }
}
