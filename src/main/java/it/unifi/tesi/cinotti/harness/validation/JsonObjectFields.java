package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Optional;

final class JsonObjectFields {

    private JsonObjectFields() {
    }

    /**
     * Controlla l'intero oggetto per categoria: campi mancanti, sconosciuti,
     * null e di tipo errato, nell'ordine indicato. A parità di categoria,
     * segue l'ordine del contratto per i campi previsti e l'ordine del JSON
     * per quelli sconosciuti.
     */
    static Optional<DeserializationError> validate(
            ObjectNode object, List<String> requiredFields
    ) {
        for (String fieldName : requiredFields) {
            if (object.get(fieldName) == null) {
                return fieldError(Code.MISSING_FIELD, fieldName);
            }
        }

        for (String fieldName : object.propertyNames()) {
            if (!requiredFields.contains(fieldName)) {
                return fieldError(Code.UNKNOWN_FIELD, fieldName);
            }
        }

        for (String fieldName : requiredFields) {
            if (object.get(fieldName).isNull()) {
                return fieldError(Code.NULL_FIELD, fieldName);
            }
        }

        for (String fieldName : requiredFields) {
            if (!object.get(fieldName).isString()) {
                return fieldError(Code.WRONG_FIELD_TYPE, fieldName);
            }
        }

        return Optional.empty();
    }

    private static Optional<DeserializationError> fieldError(Code code, String fieldName) {
        return Optional.of(new DeserializationError(code, Optional.of(fieldName)));
    }
}