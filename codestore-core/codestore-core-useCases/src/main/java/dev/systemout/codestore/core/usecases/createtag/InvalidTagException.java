package dev.systemout.codestore.core.usecases.createtag;

import dev.systemout.codestore.core.CoreException;

/**
 * Exception in case an invalid tag should be created.
 */
public class InvalidTagException extends CoreException {
    InvalidTagException(String message) {
        super(createMessage(message));
    }
}
