package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import it.unifi.tesi.cinotti.harness.validation.StrictJsonParser.RejectedJsonException;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

final class JsonOutputDeserializer {

    private JsonOutputDeserializer() {
    }

    static <T> DeserializationResult<T> deserialize(
            String rawOutput,
            List<String> requiredFields,
            Function<ObjectNode, T> createValue
    ) {
        ObjectNode object;

        try {
            object = StrictJsonParser.parseObject(rawOutput);
        } catch (RejectedJsonException exception) {
            return new DeserializationResult.Failure<>(
                    Optional.ofNullable(rawOutput),
                    parserError(exception)
            );
        }

        Optional<DeserializationError> structuralError =
                JsonObjectFields.validate(object, requiredFields);

        if (structuralError.isPresent()) {
            return new DeserializationResult.Failure<>(
                    Optional.of(rawOutput),
                    structuralError.get()
            );
        }

        return new DeserializationResult.Success<>(rawOutput, createValue.apply(object));
    }

    private static DeserializationError parserError(RejectedJsonException exception) {
        Code code = switch (exception.code()) {
            case EMPTY_INPUT -> Code.EMPTY_INPUT;
            case INVALID_JSON -> Code.INVALID_JSON;
            case TRAILING_TOKEN -> Code.TRAILING_TOKEN;
            case EXPECTED_OBJECT -> Code.EXPECTED_OBJECT;
            case DUPLICATE_KEY -> Code.DUPLICATE_KEY;
        };

        return new DeserializationError(code, Optional.empty());
    }
}