package org.demo;

import java.util.concurrent.Callable;

import jakarta.inject.Inject;

import io.quarkus.logging.Log;
import org.demo.commitmsg.CommitMessageAiService;
import org.demo.commitmsg.GitToolBox;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import picocli.CommandLine;

@CommandLine.Command
public class CommitMsg implements Callable<Integer> {

    @ConfigProperty(name = "app.commit.msg.message-format", defaultValue = """
                    These are the rules for the commit message:
                    - If the branch name is a Jira issue key (for example, `WFCORE-7715`, `WFLY-7715`) use the following format for the message to generate:
                      `[<JIRA KEY>] <SUMMARY GENERATED>`, followed by a blank line and `Jira Issue: https://redhat.atlassian.net/browse/<JIRA KEY>.
                      Add any additional body text generated below this link.
                    - Otherwise, use conventional commits for the message format.
            """)
    String messageFormat;

    @Inject
    CommitMessageAiService aiService;

    @Inject
    GitToolBox gitToolBox;

    @ConfigProperty(name = "quarkus.langchain4j.openai.api-key")
    String apiKey;

    @Override
    public Integer call() {
        if (apiKey == null || apiKey.isEmpty()) {
            Log.error("Missing AI configuration: set COMMIT_MSG_APP_MODEL_API_KEY.");
            return 1;
        }

        try {
            String stagedDiff = gitToolBox.getStagedDiff();
            if (stagedDiff.isEmpty()) {
                System.out.println("chore: no staged changes detected");
                return 1;
            }
            String branchName = gitToolBox.getCurrentBranch();

            Log.debugf("Current branch: %s", branchName);
            Log.debugf("Current staged changes detected: %s", stagedDiff);
            Log.debugf("Current messageFormat: %s", messageFormat);

            String message = aiService.generateCommitMessage(stagedDiff, messageFormat, branchName);
            System.out.println(message);
            return 0;
        } catch (RuntimeException exception) {
            Log.error("Unable to generate commit message: AI service request failed.");
            return 1;
        }
    }
}
