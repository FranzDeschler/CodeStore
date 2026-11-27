package dev.systemout.codestore.core.usecases.updatesnippet;

import dev.systemout.codestore.core.Snippet;
import dev.systemout.codestore.core.SnippetNotExistsException;

import javax.annotation.Nonnull;

public interface UpdateSnippetQuery {
    void update(@Nonnull Snippet snippet) throws SnippetNotExistsException;
}
