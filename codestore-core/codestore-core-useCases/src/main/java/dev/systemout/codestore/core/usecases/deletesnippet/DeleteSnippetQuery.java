package dev.systemout.codestore.core.usecases.deletesnippet;

import dev.systemout.codestore.core.SnippetNotExistsException;

import javax.annotation.Nonnull;

public interface DeleteSnippetQuery {
    void delete(@Nonnull String snippetId) throws SnippetNotExistsException;
}
