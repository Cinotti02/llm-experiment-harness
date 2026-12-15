package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JudgePresentationTest {

    private static final ProblemId PROBLEM_ID =
            new ProblemId(DatasetSplit.TRAIN, 0);

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", PROBLEM_ID, 1);

    private static final JudgePresentation.Entry FIRST_ENTRY =
            new JudgePresentation.Entry("A", new CandidateId(TRIAL_ID, 4));

    private static final JudgePresentation.Entry SECOND_ENTRY =
            new JudgePresentation.Entry("B", new CandidateId(TRIAL_ID, 2));

    @Test
    void shouldPreservePresentationOrderInAnImmutableCopy() {
        List<JudgePresentation.Entry> originalEntries =
                new ArrayList<>(List.of(FIRST_ENTRY, SECOND_ENTRY));

        JudgePresentation presentation = new JudgePresentation(TRIAL_ID, originalEntries);

        originalEntries.clear();

        assertEquals(List.of(FIRST_ENTRY, SECOND_ENTRY), presentation.entries());
        assertThrows(UnsupportedOperationException.class, () -> presentation.entries().clear());
    }

    @Test
    void shouldRejectAnEmptyPresentation() {
        assertThrows(IllegalArgumentException.class,
                () -> new JudgePresentation(TRIAL_ID, List.of()));
    }

    @Test
    void shouldRejectNullPresentationData() {
        assertThrows(NullPointerException.class,
                () -> new JudgePresentation(null, List.of(FIRST_ENTRY)));
        assertThrows(NullPointerException.class,
                () -> new JudgePresentation(TRIAL_ID, null));
        assertThrows(NullPointerException.class,
                () -> new JudgePresentation(TRIAL_ID, Collections.singletonList(null)));
    }

    @Test
    void shouldRejectDuplicateNeutralIds() {
        JudgePresentation.Entry duplicate = new JudgePresentation.Entry(
                FIRST_ENTRY.neutralId(), SECOND_ENTRY.candidateId()
        );

        assertThrows(IllegalArgumentException.class,
                () -> new JudgePresentation(TRIAL_ID, List.of(FIRST_ENTRY, duplicate)));
    }

    @Test
    void shouldRejectDuplicateCandidateIds() {
        JudgePresentation.Entry duplicate = new JudgePresentation.Entry(
                SECOND_ENTRY.neutralId(), FIRST_ENTRY.candidateId()
        );

        assertThrows(IllegalArgumentException.class,
                () -> new JudgePresentation(TRIAL_ID, List.of(FIRST_ENTRY, duplicate)));
    }

    @Test
    void shouldRejectCandidatesFromAnotherTrial() {
        TrialId otherTrial = new TrialId("pilot-01", PROBLEM_ID, 2);
        JudgePresentation.Entry otherEntry =
                new JudgePresentation.Entry("A", new CandidateId(otherTrial, 4));

        assertThrows(IllegalArgumentException.class,
                () -> new JudgePresentation(TRIAL_ID, List.of(otherEntry)));
    }

    @Test
    void shouldRequireBothIdsAndRejectBlankNeutralIds() {
        assertThrows(NullPointerException.class,
                () -> new JudgePresentation.Entry(null, FIRST_ENTRY.candidateId()));
        assertThrows(NullPointerException.class,
                () -> new JudgePresentation.Entry(FIRST_ENTRY.neutralId(), null));
        assertThrows(IllegalArgumentException.class,
                () -> new JudgePresentation.Entry(" \t", FIRST_ENTRY.candidateId()));
    }
}