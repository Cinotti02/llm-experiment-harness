package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.JudgePresentation;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.validation.ContentValidationError.Code;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JudgeOutputValidatorTest {

    private static final String SELECTED_ID = "A";
    private static final String JUSTIFICATION = "  The reasoning is consistent.\nThe answer follows.\t ";
    private static final String BLANK_JUSTIFICATION = " \t\r\n";
    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);
    private static final CandidateId FIRST_CANDIDATE = new CandidateId(TRIAL_ID, 4);
    private static final CandidateId SECOND_CANDIDATE = new CandidateId(TRIAL_ID, 2);
    private static final JudgePresentation PRESENTATION = new JudgePresentation(TRIAL_ID, List.of(
            new JudgePresentation.Entry(SELECTED_ID, FIRST_CANDIDATE),
            new JudgePresentation.Entry("B", SECOND_CANDIDATE)
    ));
    private static final ContentValidationError UNKNOWN_ID_ERROR =
            new ContentValidationError(Code.UNKNOWN_CANDIDATE_ID, "selected_id", Optional.empty());

    @Test
    void shouldResolveTheIdInTheGivenPresentationAndPreserveJustification() {
        JudgeOutput output = new JudgeOutput(SELECTED_ID, JUSTIFICATION);
        JudgePresentation reordered = new JudgePresentation(TRIAL_ID, List.of(
                new JudgePresentation.Entry(SELECTED_ID, SECOND_CANDIDATE),
                new JudgePresentation.Entry("B", FIRST_CANDIDATE)
        ));

        assertEquals(
                new ContentValidationResult.Success<>(new ValidatedJudgeOutput(FIRST_CANDIDATE, JUSTIFICATION)),
                JudgeOutputValidator.validate(output, PRESENTATION)
        );
        assertEquals(
                new ContentValidationResult.Success<>(new ValidatedJudgeOutput(SECOND_CANDIDATE, JUSTIFICATION)),
                JudgeOutputValidator.validate(output, reordered)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"a", " A ", "", "C"})
    void shouldRejectIdsThatDoNotMatchExactly(String selectedId) {
        JudgeOutput output = new JudgeOutput(selectedId, JUSTIFICATION);

        assertEquals(
                new ContentValidationResult.Failure<>(UNKNOWN_ID_ERROR),
                JudgeOutputValidator.validate(output, PRESENTATION)
        );
    }

    @Test
    void shouldRejectBlankJustificationForAKnownId() {
        JudgeOutput output = new JudgeOutput(SELECTED_ID, BLANK_JUSTIFICATION);
        ContentValidationError error =
                new ContentValidationError(Code.BLANK_TEXT, "justification", Optional.empty());

        assertEquals(
                new ContentValidationResult.Failure<>(error),
                JudgeOutputValidator.validate(output, PRESENTATION)
        );
    }

    @Test
    void shouldReportTheIdErrorWhenBothFieldsViolateTheContract() {
        JudgeOutput output = new JudgeOutput("C", BLANK_JUSTIFICATION);

        assertEquals(
                new ContentValidationResult.Failure<>(UNKNOWN_ID_ERROR),
                JudgeOutputValidator.validate(output, PRESENTATION)
        );
    }

    @Test
    void shouldRejectNullOutputOrPresentation() {
        JudgeOutput output = new JudgeOutput(SELECTED_ID, JUSTIFICATION);

        assertThrows(NullPointerException.class,
                () -> JudgeOutputValidator.validate(null, PRESENTATION));
        assertThrows(NullPointerException.class,
                () -> JudgeOutputValidator.validate(output, null));
    }
}
