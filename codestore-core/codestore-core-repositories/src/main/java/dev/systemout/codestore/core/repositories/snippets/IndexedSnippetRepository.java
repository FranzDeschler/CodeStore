package dev.systemout.codestore.core.repositories.snippets;

import dev.systemout.codestore.core.Snippet;
import dev.systemout.codestore.core.SnippetNotExistsException;
import dev.systemout.codestore.core.repositories.tags.TagRepository;
import dev.systemout.codestore.core.usecases.createsnippet.CreateSnippetQuery;
import dev.systemout.codestore.core.usecases.deletesnippet.DeleteSnippetQuery;
import dev.systemout.codestore.core.usecases.listsnippets.FilterProperties;
import dev.systemout.codestore.core.usecases.listsnippets.ReadSnippetsQuery;
import dev.systemout.codestore.core.usecases.listsnippets.SearchResult;
import dev.systemout.codestore.core.usecases.listsnippets.SortProperties;
import dev.systemout.codestore.core.usecases.readsnippet.ReadSnippetQuery;
import dev.systemout.codestore.core.usecases.updatesnippet.UpdateSnippetQuery;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.SortField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.stream.Stream;

import static dev.systemout.codestore.core.repositories.snippets.SnippetIndex.SnippetField;

/**
 * A decorator around the {@link FileSystemRepository} which stores code snippets in the {@link SnippetIndex}.
 */
@Primary
@Component
class IndexedSnippetRepository implements CreateSnippetQuery, UpdateSnippetQuery, DeleteSnippetQuery, ReadSnippetQuery, ReadSnippetsQuery {
    private static final Logger LOGGER = LoggerFactory.getLogger(IndexedSnippetRepository.class);

    private SnippetIndex index;
    private FileSystemRepository fsRepo;
    private TagRepository tagRepository;

    IndexedSnippetRepository(SnippetIndex index, FileSystemRepository fsRepo, TagRepository tagRepository) {
        this.index = index;
        this.fsRepo = fsRepo;
        this.tagRepository = tagRepository;
        indexAllSnippets();
    }

    @Override
    public void create(@Nonnull Snippet snippet) {
        fsRepo.create(snippet);
        index.add(snippet);
    }

    @Override
    public void update(@Nonnull Snippet snippet) throws SnippetNotExistsException {
        fsRepo.update(snippet);
        index.update(snippet);
    }

    @Override
    public void delete(@Nonnull String snippetId) throws SnippetNotExistsException {
        fsRepo.delete(snippetId);
        index.remove(snippetId);
    }

    @Override
    public SearchResult readSnippets(
            @Nonnull String search,
            @Nonnull FilterProperties filterProperties,
            @Nonnull SortProperties sortProperties
    ) {
        Query query = new QueryBuilder(search, filterProperties).build();
        SortField sortField = toSortFields(sortProperties);
        List<String> snippetIds = index.query(query, sortField);
        return new SearchResult(snippetIds.size(), fsRepo.readSnippets(snippetIds.stream()));
    }

    @Override
    public Snippet read(@Nonnull String snippetId) throws SnippetNotExistsException {
        return fsRepo.read(snippetId);
    }

    private void indexAllSnippets() {
        long startTime = System.currentTimeMillis();

        Stream<Snippet> snippetStream = fsRepo.readSnippets();
        snippetStream = snippetStream.peek(snippet -> tagRepository.add(snippet.getTags()));
        index.add(snippetStream);

        long endTime = System.currentTimeMillis();
        LOGGER.info("Indexing finished after {}ms", endTime - startTime);
    }

    private SortField toSortFields(SortProperties sortProperties) {
        return switch(sortProperties.property())
        {
            case RELEVANCE -> SortField.FIELD_SCORE;
            case TITLE -> new SortField(SnippetField.TITLE, SortField.Type.STRING, sortProperties.desc());
            case CREATED -> new SortField(SnippetField.CREATED, SortField.Type.LONG, sortProperties.desc());
            case MODIFIED -> new SortField(SnippetField.MODIFIED, SortField.Type.LONG, sortProperties.desc());
        };
    }
}
