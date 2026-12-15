package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.CandidateOutcome;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.validation.OutputValidator;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CandidateRecordSerializerTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final String RAW_OUTPUT_FIELD = "raw_output";
    private static final String ERROR_FIELD = "error";
    private static final CandidateId CANDIDATE_ID =
            new CandidateId(new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1), 3);

    @Test
    void shouldPreserveTheCandidateIdentityAndTheValidOutput() {
        String rawOutput = " \t{\"answer\":\"24/2\",\"explanation\":\" Divide by 2.\\n\"}\r\n";
        JsonNode record = serializeValidated(rawOutput);

        assertEquals(1, record.get("schema_version").intValue());
        assertEquals("pilot-01", record.get("run_id").stringValue());
        assertEquals("train", record.get("problem_id").get("split").stringValue());
        assertEquals(0, record.get("problem_id").get("source_index").intValue());
        assertEquals(1, record.get("repetition_number").intValue());
        assertEquals(3, record.get("generation_position").intValue());
        assertEquals("valid", record.get("status").stringValue());
        assertEquals(rawOutput, record.get(RAW_OUTPUT_FIELD).stringValue());
        assertEquals("12/1", record.get("answer").stringValue());
        assertEquals(" Divide by 2.\n", record.get("explanation").stringValue());
        assertFalse(record.has(ERROR_FIELD));
    }

    @Test
    void shouldPreserveTheRawOutputAndSpecificNormalizationFailure() {
        String rawOutput = " {\"answer\":\"12 kg\",\"explanation\":\" \"}\r\n";
        JsonNode record = serializeValidated(rawOutput);
        JsonNode error = record.get(ERROR_FIELD);

        assertEquals("invalid_output", record.get("status").stringValue());
        assertEquals(rawOutput, record.get(RAW_OUTPUT_FIELD).stringValue());
        assertFalse(record.has("answer"));
        assertEquals("CONTENT", error.get("stage").stringValue());
        assertEquals("INVALID_NUMERIC_ANSWER", error.get("code").stringValue());
        assertEquals("answer", error.get("field").stringValue());
        assertEquals("INVALID_FORMAT", error.get("normalization_code").stringValue());
    }

    @Test
    void shouldPreserveTheExactFieldWithAStructuralError() {
        String rawOutput = "{\"answer\":12,\"explanation\":\"Text\"}";
        JsonNode record = serializeValidated(rawOutput);
        JsonNode error = record.get(ERROR_FIELD);

        assertEquals(rawOutput, record.get(RAW_OUTPUT_FIELD).stringValue());
        assertEquals("STRUCTURE", error.get("stage").stringValue());
        assertEquals("WRONG_FIELD_TYPE", error.get("code").stringValue());
        assertEquals("answer", error.get("field").stringValue());
        assertFalse(error.has("normalization_code"));
    }

    @Test
    void shouldDistinguishAbsentOutputFromAnEmptyString() {
        JsonNode absent = serializeValidated(null);
        JsonNode empty = serializeValidated("");
        JsonNode error = absent.get(ERROR_FIELD);

        assertTrue(absent.get(RAW_OUTPUT_FIELD).isNull());
        assertEquals("", empty.get(RAW_OUTPUT_FIELD).stringValue());
        assertEquals(error, empty.get(ERROR_FIELD));
        assertEquals("PARSING", error.get("stage").stringValue());
        assertEquals("EMPTY_INPUT", error.get("code").stringValue());
        assertFalse(error.has("field"));
    }

    @Test
    void shouldPreserveTheTechnicalFailureReasonAndPartialOutput() {
        String partialOutput = " \r\n{\"answer\":";
        CandidateOutcome.TechnicalFailure failure =
                new CandidateOutcome.TechnicalFailure("Connection closed early");

        JsonNode record = MAPPER.readTree(CandidateRecordSerializer.serializeTechnicalFailure(
                CANDIDATE_ID, failure, Optional.of(partialOutput)
        ));

        assertEquals("technical_failure", record.get("status").stringValue());
        assertEquals(partialOutput, record.get(RAW_OUTPUT_FIELD).stringValue());
        assertEquals(failure.reason(), record.get(ERROR_FIELD).get("reason").stringValue());
    }

    private static JsonNode serializeValidated(String rawOutput) {
        return MAPPER.readTree(CandidateRecordSerializer.serialize(
                CANDIDATE_ID, OutputValidator.validateSolver(rawOutput)
        ));
    }
}
