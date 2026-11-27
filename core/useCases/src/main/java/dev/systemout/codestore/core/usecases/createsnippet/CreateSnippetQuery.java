package dev.systemout.codestore.core.usecases.createsnippet;

import dev.systemout.codestore.core.Snippet;

import javax.annotation.Nonnull;

public interface CreateSnippetQuery {
    void create(@Nonnull Snippet snippet);
}
