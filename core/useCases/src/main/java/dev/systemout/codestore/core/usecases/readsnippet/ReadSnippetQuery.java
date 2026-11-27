package dev.systemout.codestore.core.usecases.readsnippet;

import dev.systemout.codestore.core.Snippet;
import dev.systemout.codestore.core.SnippetNotExistsException;

import javax.annotation.Nonnull;

public interface ReadSnippetQuery {
    Snippet read(@Nonnull String snippetId) throws SnippetNotExistsException;
}
