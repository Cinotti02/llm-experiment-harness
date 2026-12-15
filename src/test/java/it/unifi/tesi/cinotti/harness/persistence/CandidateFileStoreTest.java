package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.validation.OutputValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CandidateFileStoreTest {

    private static final String RUN_ID = "pilot-01";
    private static final CandidateId CANDIDATE_ID =
            new CandidateId(new TrialId(RUN_ID, new ProblemId(DatasetSplit.TRAIN, 0), 1), 3);
    private static final String FIRST_JSON = "{\"value\":\"first\"}";
    private static final String SECOND_JSON = "{\"value\":\"second\"}";

    @TempDir
    Path runDirectory;

    @Test
    void shouldSaveTheSerializedRecordAtTheCandidatePath() throws IOException {
        CandidateFileLayout layout = new CandidateFileLayout(runDirectory, RUN_ID);
        CandidateFileStore store = new CandidateFileStore(layout);
        String rawOutput = " \t{\"answer\":\"12 kg\",\"explanation\":\"Gi\u00e0 calcolato.\"}\r\n";
        String json = CandidateRecordSerializer.serialize(
                CANDIDATE_ID, OutputValidator.validateSolver(rawOutput)
        );

        Path savedFile = store.save(CANDIDATE_ID, json);

        assertEquals(layout.candidateFile(CANDIDATE_ID), savedFile);
        assertEquals(json, Files.readString(savedFile, UTF_8));
        assertOnlyCandidateFileExists(savedFile);
    }

    @Test
    void shouldRejectAnExistingCandidateAndPreserveItsContents() throws IOException {
        CandidateFileLayout layout = new CandidateFileLayout(runDirectory, RUN_ID);
        Path savedFile = new CandidateFileStore(layout).save(CANDIDATE_ID, FIRST_JSON);
        CandidateFileStore reopenedStore = new CandidateFileStore(layout);

        assertThrows(FileAlreadyExistsException.class,
                () -> reopenedStore.save(CANDIDATE_ID, SECOND_JSON));
        assertEquals(FIRST_JSON, Files.readString(savedFile, UTF_8));
        assertOnlyCandidateFileExists(savedFile);
    }

    @Test
    void shouldPublishOnlyOneRecordWhenTwoWritersSaveTheSameCandidate() throws Exception {
        CandidateFileLayout layout = new CandidateFileLayout(runDirectory, RUN_ID);
        List<Callable<Boolean>> writes = List.of(
                () -> trySave(new CandidateFileStore(layout), FIRST_JSON),
                () -> trySave(new CandidateFileStore(layout), SECOND_JSON)
        );

        try (ExecutorService executor = Executors.newFixedThreadPool(writes.size())) {
            List<Future<Boolean>> results = executor.invokeAll(writes, 10, TimeUnit.SECONDS);
            boolean firstSaved = results.get(0).get();
            boolean secondSaved = results.get(1).get();

            assertTrue(firstSaved ^ secondSaved);
            Path savedFile = layout.candidateFile(CANDIDATE_ID);
            assertEquals(firstSaved ? FIRST_JSON : SECOND_JSON, Files.readString(savedFile, UTF_8));
            assertOnlyCandidateFileExists(savedFile);
        }
    }

    @Test
    void shouldRemoveTheTemporaryFileWhenWritingFails() throws IOException {
        CandidateFileLayout layout = new CandidateFileLayout(runDirectory, RUN_ID);
        CandidateFileStore store = new CandidateFileStore(layout);
        Path candidateFile = layout.candidateFile(CANDIDATE_ID);

        assertThrows(IOException.class, () -> store.save(CANDIDATE_ID, "{\"value\":\"\uD800\"}"));
        assertFalse(Files.exists(candidateFile));

        try (Stream<Path> files = Files.list(candidateFile.getParent())) {
            assertEquals(List.of(), files.toList());
        }
    }

    private static boolean trySave(CandidateFileStore store, String json) throws IOException {
        try {
            store.save(CANDIDATE_ID, json);
            return true;
        } catch (FileAlreadyExistsException exception) {
            return false;
        }
    }

    private static void assertOnlyCandidateFileExists(Path candidateFile) throws IOException {
        try (Stream<Path> files = Files.list(candidateFile.getParent())) {
            assertEquals(List.of(candidateFile), files.toList());
        }
    }
}
