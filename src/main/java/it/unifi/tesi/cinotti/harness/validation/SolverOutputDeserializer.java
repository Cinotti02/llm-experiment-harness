package it.unifi.tesi.cinotti.harness.validation;

import java.util.List;

public final class SolverOutputDeserializer {

    private static final String ANSWER_FIELD = "answer";
    private static final String EXPLANATION_FIELD = "explanation";
    private static final List<String> REQUIRED_FIELDS =
            List.of(ANSWER_FIELD, EXPLANATION_FIELD);

    private SolverOutputDeserializer() {
    }

    public static DeserializationResult<SolverOutput> deserialize(String rawOutput) {
        return JsonOutputDeserializer.deserialize(
                rawOutput,
                REQUIRED_FIELDS,
                object -> new SolverOutput(
                        object.get(ANSWER_FIELD).stringValue(),
                        object.get(EXPLANATION_FIELD).stringValue()
                )
        );
    }
}
