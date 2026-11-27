package dev.systemout.codestore.core.api.snippets;

import dev.systemout.codestore.core.SnippetNotExistsException;
import dev.systemout.codestore.core.usecases.readsnippet.ReadSnippet;
import dev.systemout.jsonapi.document.JsonApiDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Nonnull;

@RestController
@RequestMapping(path = SnippetCollectionResource.PATH, produces = JsonApiDocument.MEDIA_TYPE)
public class ReadSnippetController {
    private final ReadSnippet readSnippetUseCase;

    @Autowired
    public ReadSnippetController(@Nonnull ReadSnippet readSnippetUseCase) {
        this.readSnippetUseCase = readSnippetUseCase;
    }

    @GetMapping("/{snippetId}")
    public JsonApiDocument getSnippet(@PathVariable("snippetId") String snippetId) throws SnippetNotExistsException {
        var snippet = readSnippetUseCase.read(snippetId);
        return new SnippetResource(snippet).asDocument();
    }
}
