package dev.systemout.codestore.client.usecases.readsnippet;

import dev.systemout.codestore.client.Snippet;

import javax.annotation.Nonnull;

/**
 * Use Case: read a single code snippet.
 */
public interface ReadSnippetUseCase {
    /**
     * Reads the code snippet with the given URI.
     * @param snippetUri the URI of the snippet to read.
     * @return the corresponding code snippet.
     */
    @Nonnull
    Snippet readSnippet(String snippetUri);
}
