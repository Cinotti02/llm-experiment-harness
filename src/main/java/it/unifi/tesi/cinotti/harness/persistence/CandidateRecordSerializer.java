package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.CandidateOutcome;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.validation.OutputValidationResult;
import it.unifi.tesi.cinotti.harness.validation.ValidatedSolverOutput;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public final class CandidateRecordSerializer {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final int SCHEMA_VERSION = 1;
    private static final String STATUS_FIELD = "status";
    private static final String RAW_OUTPUT_FIELD = "raw_output";
    private static final String ERROR_FIELD = "error";

    private CandidateRecordSerializer() {
    }

    public static String serialize(
            CandidateId candidateId,
            OutputValidationResult<ValidatedSolverOutput> result
    ) {
        Objects.requireNonNull(result, "Solver validation result must not be null");

        ObjectNode record = createRecord(candidateId);

        switch (result) {
            case OutputValidationResult.Success<ValidatedSolverOutput> success -> {
                record.put(STATUS_FIELD, "valid");
                record.put(RAW_OUTPUT_FIELD, success.rawOutput());
                record.put("answer", success.value().answer().toString());
                record.put("explanation", success.value().explanation());
            }
            case OutputValidationResult.DeserializationFailure<ValidatedSolverOutput> failure -> {
                record.put(RAW_OUTPUT_FIELD, failure.rawOutput().orElse(null));
                ObjectNode error = addValidationError(
                        record, failure.error().phase().name(), failure.error().code().name()
                );
                failure.error().fieldName().ifPresent(fieldName -> error.put("field", fieldName));
            }
            case OutputValidationResult.ContentFailure<ValidatedSolverOutput> failure -> {
                record.put(RAW_OUTPUT_FIELD, failure.rawOutput());
                ObjectNode error = addValidationError(record, "CONTENT", failure.error().code().name());
                error.put("field", failure.error().fieldName());
                failure.error().normalizationError()
                        .ifPresent(cause -> error.put("normalization_code", cause.name()));
            }
        }

        return MAPPER.writeValueAsString(record);
    }

    public static String serializeTechnicalFailure(
            CandidateId candidateId,
            CandidateOutcome.TechnicalFailure failure,
            Optional<String> rawOutput
    ) {
        Objects.requireNonNull(failure, "Technical failure must not be null");
        Objects.requireNonNull(rawOutput, "Raw output must not be null");

        ObjectNode record = createRecord(candidateId);
        record.put(STATUS_FIELD, "technical_failure");
        record.put(RAW_OUTPUT_FIELD, rawOutput.orElse(null));
        record.putObject(ERROR_FIELD).put("reason", failure.reason());

        return MAPPER.writeValueAsString(record);
    }

    private static ObjectNode createRecord(CandidateId candidateId) {
        Objects.requireNonNull(candidateId, "Candidate ID must not be null");

        TrialId trialId = candidateId.trialId();
        ProblemId problemId = trialId.problemId();
        ObjectNode record = MAPPER.createObjectNode();

        record.put("schema_version", SCHEMA_VERSION);
        record.put("run_id", trialId.runId());

        ObjectNode problem = record.putObject("problem_id");
        problem.put("split", problemId.split().name().toLowerCase(Locale.ROOT));
        problem.put("source_index", problemId.sourceIndex());

        record.put("repetition_number", trialId.repetitionNumber());
        record.put("generation_position", candidateId.generationPosition());

        return record;
    }

    private static ObjectNode addValidationError(ObjectNode record, String stage, String code) {
        record.put(STATUS_FIELD, "invalid_output");

        ObjectNode error = record.putObject(ERROR_FIELD);
        error.put("stage", stage);
        error.put("code", code);

        return error;
    }
}
