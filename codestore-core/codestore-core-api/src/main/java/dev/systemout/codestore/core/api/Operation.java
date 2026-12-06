package dev.systemout.codestore.core.api;

import com.fasterxml.jackson.annotation.JsonGetter;

import javax.annotation.Nonnull;

/**
 * Represents an operation which is allowed to be executed on the corresponding resource.
 * It is always part of a {@link ResourceMetaInfo} object.
 */
public record Operation(@JsonGetter("operation") String operation, @JsonGetter("method") String method,
                        @JsonGetter("href") String href) {
    public Operation(@Nonnull String operation, @Nonnull String method, @Nonnull String href) {
        this.operation = operation;
        this.method = method;
        this.href = href;
    }
}
