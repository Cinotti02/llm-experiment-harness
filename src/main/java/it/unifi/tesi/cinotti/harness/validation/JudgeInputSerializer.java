package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.CandidateOutcome;
import it.unifi.tesi.cinotti.harness.model.JudgePresentation;
import it.unifi.tesi.cinotti.harness.model.Problem;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.Map;
import java.util.Objects;

public final class JudgeInputSerializer {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private JudgeInputSerializer() {
    }

    public static String serialize(
            Problem problem,
            JudgePresentation presentation,
            Map<CandidateId, CandidateOutcome.Valid> validCandidates
    ) {
        Objects.requireNonNull(problem, "Problem must not be null");
        Objects.requireNonNull(presentation, "Judge presentation must not be null");
        Objects.requireNonNull(validCandidates, "Valid candidates must not be null");

        if (!problem.id().equals(presentation.trialId().problemId())) {
            throw new IllegalArgumentException("Problem ID must match the presentation trial");
        }

        Map<CandidateId, CandidateOutcome.Valid> candidatesById = Map.copyOf(validCandidates);

        if (candidatesById.size() != presentation.entries().size()) {
            throw new IllegalArgumentException("Valid candidates must match the presentation");
        }

        ObjectNode input = MAPPER.createObjectNode();
        input.put("question", problem.question());
        ArrayNode candidates = input.putArray("candidates");

        for (JudgePresentation.Entry entry : presentation.entries()) {
            CandidateOutcome.Valid candidate = candidatesById.get(entry.candidateId());

            if (candidate == null) {
                throw new IllegalArgumentException("Missing valid candidate for " + entry.candidateId());
            }

            ObjectNode candidateInput = candidates.addObject();
            candidateInput.put("id", entry.neutralId());
            candidateInput.put("answer", candidate.answer().toString());
            candidateInput.put("explanation", candidate.explanation());
        }

        return MAPPER.writeValueAsString(input);
    }
}
