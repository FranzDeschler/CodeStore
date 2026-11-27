package dev.systemout.codestore.core.usecases.updatesnippet;

import dev.systemout.codestore.core.Injectable;
import dev.systemout.codestore.core.Snippet;
import dev.systemout.codestore.core.SnippetNotExistsException;
import dev.systemout.codestore.core.usecases.readsnippet.ReadSnippet;
import dev.systemout.codestore.core.validation.InvalidSnippetException;
import dev.systemout.codestore.core.validation.SnippetValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.time.OffsetDateTime;

/**
 * Use case: update a code snippet.
 */
@Injectable
public class UpdateSnippet {
    private static final Logger LOGGER = LoggerFactory.getLogger(UpdateSnippet.class);

    private final ReadSnippet readSnippetUseCase;
    private final UpdateSnippetQuery query;
    private final SnippetValidator validator;

    public UpdateSnippet(ReadSnippet readSnippetUseCase, UpdateSnippetQuery query, SnippetValidator validator) {
        this.readSnippetUseCase = readSnippetUseCase;
        this.query = query;
        this.validator = validator;
    }

    /**
     * Updates the code snippet represented by the given dto.
     *
     * @param dto a dto representing the snippet to update.
     * @throws SnippetNotExistsException if the code snippet does not exist.
     * @throws InvalidSnippetException   if the code snippet is invalid.
     */
    public void update(@Nonnull UpdatedSnippetDto dto) throws SnippetNotExistsException, InvalidSnippetException {
        Snippet currentSnippet = readSnippetUseCase.read(dto.id());
        Snippet updatedSnippet = Snippet.builder()
                                        .id(currentSnippet.getId())
                                        .created(currentSnippet.getCreated())
                                        .modified(OffsetDateTime.now())
                                        .language(dto.language())
                                        .title(dto.title())
                                        .code(dto.code())
                                        .tags(dto.tags())
                                        .description(dto.description())
                                        .build();

        validator.validate(updatedSnippet);
        query.update(updatedSnippet);
        LOGGER.info("Updated Snippet {}", updatedSnippet.getId());
    }
}
