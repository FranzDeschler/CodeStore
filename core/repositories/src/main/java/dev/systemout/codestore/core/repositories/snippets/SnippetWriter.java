package dev.systemout.codestore.core.repositories.snippets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.systemout.codestore.core.Snippet;
import dev.systemout.codestore.core.repositories.File;
import dev.systemout.codestore.core.repositories.RepositoryException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
class SnippetWriter {
    private final ObjectMapper objectMapper;

    SnippetWriter(@Qualifier("snippetMapper") ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    void write(Snippet snippet, File file) {
        var dto = new PersistentSnippetDto(
                snippet.getLanguage().getId(),
                snippet.getTitle(),
                snippet.getDescription(),
                snippet.getCode(),
                snippet.getTags(),
                snippet.getCreated().toString(),
                Objects.toString(snippet.getModified(), null)
        );

        try {
            file.write(objectMapper.writeValueAsString(dto));
        } catch (JsonProcessingException exception) {
            throw new RepositoryException(exception, "file.couldNotSave", file);
        }
    }
}
