package org.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.demo.commitmsg.CommitMessageAiService;
import org.demo.commitmsg.GitToolBox;
import org.junit.jupiter.api.Test;

class CommitMsgTest {

    @Test
    void generatesMessageFromStagedChanges() {
        CommitMsg command = new CommitMsg();
        MockGitToolBox gitToolBox = new MockGitToolBox("staged diff", "feature/example");
        MockAiService aiService = new MockAiService();
        command.apiKey = "test-key";
        command.messageFormat = "test format";
        command.gitToolBox = gitToolBox;
        command.aiService = aiService;

        assertEquals(0, command.call());
        assertTrue(gitToolBox.diffRequested);
        assertTrue(gitToolBox.branchRequested);
        assertEquals("staged diff", aiService.gitDiff);
        assertEquals("test format", aiService.messageFormat);
        assertEquals("feature/example", aiService.branchName);
        assertEquals("test commit message", aiService.result);
    }

    @Test
    void skipsMessageGenerationWhenThereAreNoStagedChanges() {
        CommitMsg command = new CommitMsg();
        MockGitToolBox gitToolBox = new MockGitToolBox("", "unused");
        MockAiService aiService = new MockAiService();
        command.apiKey = "test-key";
        command.gitToolBox = gitToolBox;
        command.aiService = aiService;

        assertEquals(1, command.call());
        assertFalse(gitToolBox.branchRequested);
        assertEquals(0, aiService.callCount);
    }

    @Test
    void skipsGitAndMessageGenerationWhenApiKeyIsMissing() {
        CommitMsg command = new CommitMsg();
        MockGitToolBox gitToolBox = new MockGitToolBox("staged diff", "unused");
        MockAiService aiService = new MockAiService();
        command.apiKey = "";
        command.gitToolBox = gitToolBox;
        command.aiService = aiService;

        assertEquals(1, command.call());
        assertFalse(gitToolBox.diffRequested);
        assertFalse(gitToolBox.branchRequested);
        assertEquals(0, aiService.callCount);
    }

    private static class MockGitToolBox extends GitToolBox {

        private final String stagedDiff;
        private final String branchName;
        private boolean diffRequested;
        private boolean branchRequested;

        MockGitToolBox(String stagedDiff, String branchName) {
            this.stagedDiff = stagedDiff;
            this.branchName = branchName;
        }

        @Override
        public String getStagedDiff() {
            diffRequested = true;
            return stagedDiff;
        }

        @Override
        public String getCurrentBranch() {
            branchRequested = true;
            return branchName;
        }
    }

    private static class MockAiService implements CommitMessageAiService {

        private int callCount;
        private String gitDiff;
        private String messageFormat;
        private String branchName;
        private final String result = "test commit message";

        @Override
        public String generateCommitMessage(String gitDiff, String messageFormat, String branchName) {
            callCount++;
            this.gitDiff = gitDiff;
            this.messageFormat = messageFormat;
            this.branchName = branchName;
            return result;
        }
    }
}
