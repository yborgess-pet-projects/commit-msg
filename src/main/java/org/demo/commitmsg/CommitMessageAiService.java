package org.demo.commitmsg;

import dev.langchain4j.service.SystemMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

import jakarta.enterprise.context.ApplicationScoped;

@RegisterAiService()
@SystemMessage("""
        Generate one concise, accurate commit message using only the staged changes provided as:
        {gitDiff}
        Use a concise imperative subject and an optional body.
        The current branch name is {branchName}
        Use the following format for the message generated:
        {messageFormat}
        Never invent or infer changes that are not present in the staged diff.
        """)
@ApplicationScoped
public interface CommitMessageAiService {

    String generateCommitMessage(String gitDiff, String messageFormat, String branchName);
}
