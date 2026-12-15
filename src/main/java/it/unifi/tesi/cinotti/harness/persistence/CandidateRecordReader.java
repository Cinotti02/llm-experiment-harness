package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class CandidateRecordReader {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    private static final int SUPPORTED_SCHEMA_VERSION = 1;

    private final CandidateFileLayout layout;

    public CandidateRecordReader(CandidateFileLayout layout) {
        this.layout = Objects.requireNonNull(layout, "Candidate file layout must not be null");
    }

    /**
     * Rilegge il record della posizione richiesta. L'assenza del file
     * definitivo restituisce un Optional vuoto.
     */
    public Optional<ObjectNode> read(CandidateId candidateId) throws IOException {
        Path candidateFile = layout.candidateFile(candidateId);
        String json;

        try {
            json = Files.readString(candidateFile, UTF_8);
        } catch (NoSuchFileException missingFile) {
            return Optional.empty();
        } catch (CharacterCodingException invalidEncoding) {
            throw new IOException("Invalid UTF-8 in candidate file: " + candidateFile, invalidEncoding);
        }

        JsonNode node;

        try {
            node = MAPPER.readTree(json);
        } catch (JacksonException invalidJson) {
            throw new IOException("Invalid JSON in candidate file: " + candidateFile, invalidJson);
        }

        if (!(node instanceof ObjectNode record)) {
            throw new IOException("Expected a JSON object in candidate file: " + candidateFile);
        }

        if (!matchesInteger(record.path("schema_version"), SUPPORTED_SCHEMA_VERSION)) {
            throw new IOException("Unsupported schema version in candidate file: " + candidateFile);
        }

        if (!matchesCandidate(record, candidateId)) {
            throw new IOException("Candidate identity does not match file: " + candidateFile);
        }

        if (!hasOutcome(record)) {
            throw new IOException("Invalid outcome in candidate file: " + candidateFile);
        }

        return Optional.of(record);
    }

    private static boolean matchesCandidate(ObjectNode record, CandidateId candidateId) {
        TrialId trialId = candidateId.trialId();
        ProblemId problemId = trialId.problemId();
        JsonNode problem = record.path("problem_id");
        String split = problemId.split().name().toLowerCase(Locale.ROOT);

        return matchesText(record.path("run_id"), trialId.runId())
                && problem.isObject()
                && matchesText(problem.path("split"), split)
                && matchesInteger(problem.path("source_index"), problemId.sourceIndex())
                && matchesInteger(record.path("repetition_number"), trialId.repetitionNumber())
                && matchesInteger(record.path("generation_position"), candidateId.generationPosition());
    }

    private static boolean matchesText(JsonNode value, String expected) {
        return value.isString() && expected.equals(value.stringValue());
    }

    private static boolean matchesInteger(JsonNode value, int expected) {
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() == expected;
    }

    private static boolean hasOutcome(ObjectNode record) {
        JsonNode status = record.path("status");
        JsonNode rawOutput = record.path("raw_output");
        JsonNode error = record.path("error");

        if (!status.isString() || !(rawOutput.isString() || rawOutput.isNull())) {
            return false;
        }

        return switch (status.stringValue()) {
            case "valid" -> rawOutput.isString()
                    && record.path("answer").isString()
                    && record.path("explanation").isString();
            case "invalid_output" -> error.isObject()
                    && error.path("stage").isString()
                    && error.path("code").isString();
            case "technical_failure" -> error.isObject() && error.path("reason").isString();
            default -> false;
        };
    }
}
