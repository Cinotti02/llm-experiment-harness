package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.CandidateOutcome;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.JudgePresentation;
import it.unifi.tesi.cinotti.harness.model.Problem;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JudgeInputSerializerTest {

    private static final ProblemId PROBLEM_ID = new ProblemId(DatasetSplit.TRAIN, 0);
    private static final Problem PROBLEM = new Problem(PROBLEM_ID, "  What is \"6 + 6\"?\n");
    private static final TrialId TRIAL_ID = new TrialId("pilot-01", PROBLEM_ID, 1);
    private static final CandidateId FIRST_CANDIDATE_ID = new CandidateId(TRIAL_ID, 1);
    private static final CandidateId FOURTH_CANDIDATE_ID = new CandidateId(TRIAL_ID, 4);
    private static final CandidateId UNPRESENTED_CANDIDATE_ID = new CandidateId(TRIAL_ID, 2);
    private static final RationalNumber ANSWER = new RationalNumber(BigInteger.valueOf(12), BigInteger.ONE);

    private static final CandidateOutcome.Valid FIRST_CANDIDATE = new CandidateOutcome.Valid(
            "{\"answer\":\"12\",\"explanation\":\"Adding six and six.\"}",
            ANSWER,
            "Adding six and six."
    );

    private static final CandidateOutcome.Valid FOURTH_CANDIDATE = new CandidateOutcome.Valid(
            "{\"answer\":\"24/2\",\"explanation\":\"  Twice six.\\n\"}",
            ANSWER,
            "  Twice six.\n"
    );

    private static final JudgePresentation PRESENTATION = new JudgePresentation(TRIAL_ID, List.of(
            new JudgePresentation.Entry("A", FOURTH_CANDIDATE_ID),
            new JudgePresentation.Entry("B", FIRST_CANDIDATE_ID)
    ));

    private static final Map<CandidateId, CandidateOutcome.Valid> VALID_CANDIDATES = Map.of(
            FIRST_CANDIDATE_ID, FIRST_CANDIDATE,
            FOURTH_CANDIDATE_ID, FOURTH_CANDIDATE
    );

    @Test
    void shouldSerializeOnlyContractFieldsInPresentationOrder() {
        String expected = """
                {
                  "question": "  What is \\"6 + 6\\"?\\n",
                  "candidates": [
                    {"id": "A", "answer": "12/1", "explanation": "  Twice six.\\n"},
                    {"id": "B", "answer": "12/1", "explanation": "Adding six and six."}
                  ]
                }
                """;

        String json = JudgeInputSerializer.serialize(PROBLEM, PRESENTATION, VALID_CANDIDATES);

        assertEquals(StrictJsonParser.parseObject(expected), StrictJsonParser.parseObject(json));
    }

    @Test
    void shouldRejectAProblemDifferentFromThePresentationProblem() {
        Problem otherProblem = new Problem(new ProblemId(DatasetSplit.TRAIN, 1), PROBLEM.question());

        assertThrows(IllegalArgumentException.class,
                () -> JudgeInputSerializer.serialize(otherProblem, PRESENTATION, VALID_CANDIDATES));
    }

    @Test
    void shouldRejectAMissingCandidate() {
        Map<CandidateId, CandidateOutcome.Valid> incomplete = Map.of(FIRST_CANDIDATE_ID, FIRST_CANDIDATE);

        assertThrows(IllegalArgumentException.class,
                () -> JudgeInputSerializer.serialize(PROBLEM, PRESENTATION, incomplete));
    }

    @Test
    void shouldRejectACandidateSubstitutionEvenWhenThePoolSizeMatches() {
        Map<CandidateId, CandidateOutcome.Valid> mismatched = Map.of(
                FIRST_CANDIDATE_ID, FIRST_CANDIDATE,
                UNPRESENTED_CANDIDATE_ID, FOURTH_CANDIDATE
        );

        assertThrows(IllegalArgumentException.class,
                () -> JudgeInputSerializer.serialize(PROBLEM, PRESENTATION, mismatched));
    }

    @Test
    void shouldRejectAnUnpresentedValidCandidate() {
        Map<CandidateId, CandidateOutcome.Valid> expanded = Map.of(
                FIRST_CANDIDATE_ID, FIRST_CANDIDATE,
                FOURTH_CANDIDATE_ID, FOURTH_CANDIDATE,
                UNPRESENTED_CANDIDATE_ID, FIRST_CANDIDATE
        );

        assertThrows(IllegalArgumentException.class,
                () -> JudgeInputSerializer.serialize(PROBLEM, PRESENTATION, expanded));
    }
}
