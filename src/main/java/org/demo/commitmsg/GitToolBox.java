package org.demo.commitmsg;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.logging.Log;

@ApplicationScoped
public class GitToolBox {

    private static final Duration PROCESS_TIMEOUT = Duration.ofSeconds(30);

    private final Path invocationDirectory;
    private final Duration processTimeout = PROCESS_TIMEOUT;

    public GitToolBox() {
        this(Path.of(""));
    }

    GitToolBox(Path invocationDirectory) {
        this.invocationDirectory = invocationDirectory.toAbsolutePath().normalize();
        Log.debug("Creating GitToolBox under " + this.invocationDirectory);
    }

    public String getStagedDiff() {
        byte[] diff = runGit(invocationDirectory,
                List.of("diff", "--staged", "--diff-algorithm=minimal", "--no-ext-diff", "--no-textconv", "--no-color"))
                .stdout();
        return decodeUtf8(diff);
    }

    public String getCurrentBranch() {
        byte[] branch = runGit(invocationDirectory, List.of("branch", "--show-current")).stdout();
        String decoded = decodeUtf8(branch);
        if (decoded.endsWith("\r\n")) {
            return decoded.substring(0, decoded.length() - 2);
        }
        if (decoded.endsWith("\n") || decoded.endsWith("\r")) {
            return decoded.substring(0, decoded.length() - 1);
        }
        return decoded;
    }

    private String decodeUtf8(byte[] output) {
        try {
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(output)).toString();
        } catch (CharacterCodingException exception) {
            throw new GitFailure("Git returned data that is not valid UTF-8.", exception);
        }
    }

    private ProcessResult runGit(Path directory, List<String> arguments) {
        List<String> command = new ArrayList<>(arguments.size() + 1);
        String gitExecutable = "git";
        command.add(gitExecutable);
        command.addAll(arguments);
        Process process;
        try {
            process = new ProcessBuilder(command).directory(directory.toFile()).start();

        } catch (IOException exception) {
            throw new GitFailure("Unable to start Git: " + exception.getMessage(), exception);
        }

        FutureTask<byte[]> stdoutTask = streamTask(process.getInputStream());
        FutureTask<byte[]> stderrTask = streamTask(process.getErrorStream());
        Thread.ofVirtual().start(stdoutTask);
        Thread.ofVirtual().start(stderrTask);

        boolean completed;
        try {
            completed = process.waitFor(processTimeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException exception) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new GitFailure("Git retrieval was interrupted.", exception);
        }

        if (!completed) {
            process.destroyForcibly();
            try {
                process.waitFor();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            throw new GitFailure("Git retrieval timed out after " + processTimeout.toSeconds() + " seconds.");
        }

        byte[] stdout = getOutput(stdoutTask);
        byte[] stderr = getOutput(stderrTask);
        if (process.exitValue() != 0) {
            String details = new String(stderr, 0, Math.min(stderr.length, 2000), StandardCharsets.UTF_8).strip();
            String message = "Git command failed with exit code " + process.exitValue();
            if (!details.isEmpty()) {
                message += ": " + details;
            }
            throw new GitFailure(message);
        }
        return new ProcessResult(stdout);
    }

    private FutureTask<byte[]> streamTask(InputStream input) {
        return new FutureTask<>(() -> {
            try (input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                input.transferTo(output);
                return output.toByteArray();
            }
        });
    }

    private byte[] getOutput(FutureTask<byte[]> task) {
        try {
            return task.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new GitFailure("Git retrieval was interrupted.", exception);
        } catch (ExecutionException exception) {
            throw new GitFailure("Unable to read Git output.", exception.getCause());
        }
    }

    private record ProcessResult(byte[] stdout) {
    }

    private static class GitFailure extends RuntimeException {

        GitFailure(String message) {
            super(message);
        }

        GitFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
