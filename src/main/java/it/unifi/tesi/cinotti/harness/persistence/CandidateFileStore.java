package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class CandidateFileStore {

    private final CandidateFileLayout layout;

    public CandidateFileStore(CandidateFileLayout layout) {
        this.layout = Objects.requireNonNull(layout, "Candidate file layout must not be null");
    }

    /**
     * Salva il JSON serializzato. Il filesystem deve supportare gli hard link.
     * Un percorso definitivo già occupato fa fallire il salvataggio.
     */
    public Path save(CandidateId candidateId, String json) throws IOException {
        Objects.requireNonNull(json, "Candidate JSON must not be null");

        if (json.isBlank()) {
            throw new IllegalArgumentException("Candidate JSON must not be blank");
        }

        Path candidateFile = layout.candidateFile(candidateId);
        Path directory = Files.createDirectories(candidateFile.getParent());
        Path temporaryFile = Files.createTempFile(directory, "candidate-", ".tmp");

        try {
            Files.writeString(temporaryFile, json, UTF_8);

            try (FileChannel channel = FileChannel.open(temporaryFile, StandardOpenOption.WRITE)) {
                channel.force(true);
            }

            // Il nuovo nome punta al file completo. Un nome già occupato viene rifiutato.
            Files.createLink(candidateFile, temporaryFile);
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupFailure) {
                exception.addSuppressed(cleanupFailure);
            }

            throw exception;
        }

        Files.delete(temporaryFile);
        return candidateFile;
    }
}
