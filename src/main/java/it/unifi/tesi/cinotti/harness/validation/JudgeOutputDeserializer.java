package it.unifi.tesi.cinotti.harness.validation;

import java.util.List;

public final class JudgeOutputDeserializer {

    private static final String SELECTED_ID_FIELD = "selected_id";
    private static final String JUSTIFICATION_FIELD = "justification";
    private static final List<String> REQUIRED_FIELDS =
            List.of(SELECTED_ID_FIELD, JUSTIFICATION_FIELD);

    private JudgeOutputDeserializer() {
    }

    public static DeserializationResult<JudgeOutput> deserialize(String rawOutput) {
        return JsonOutputDeserializer.deserialize(
                rawOutput,
                REQUIRED_FIELDS,
                object -> new JudgeOutput(
                        object.get(SELECTED_ID_FIELD).stringValue(),
                        object.get(JUSTIFICATION_FIELD).stringValue()
                )
        );
    }
}
