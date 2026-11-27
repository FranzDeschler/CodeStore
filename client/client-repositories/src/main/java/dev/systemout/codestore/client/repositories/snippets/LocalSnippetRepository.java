package dev.systemout.codestore.client.repositories.snippets;

import dev.systemout.codestore.client.Injectable;
import dev.systemout.codestore.client.Language;
import dev.systemout.codestore.client.Permission;
import dev.systemout.codestore.client.Snippet;
import dev.systemout.codestore.client.repositories.HttpClient;
import dev.systemout.codestore.client.repositories.ResourceMetaInfo;
import dev.systemout.codestore.client.repositories.language.LanguageResource;
import dev.systemout.codestore.client.repositories.language.LocalLanguageRepository;
import dev.systemout.codestore.client.repositories.tags.LocalTagRepository;
import dev.systemout.codestore.client.repositories.tags.TagResource;
import dev.systemout.codestore.client.usecases.createsnippet.CreateSnippetUseCase;
import dev.systemout.codestore.client.usecases.createsnippet.NewSnippetDto;
import dev.systemout.codestore.client.usecases.deletesnippet.DeleteSnippetUseCase;
import dev.systemout.codestore.client.usecases.listsnippets.*;
import dev.systemout.codestore.client.usecases.readsnippet.ReadSnippetUseCase;
import dev.systemout.codestore.client.usecases.updatesnippet.UpdateSnippetUseCase;
import dev.systemout.codestore.client.usecases.updatesnippet.UpdatedSnippetDto;
import dev.systemout.jsonapi.document.SingleResourceDocument;
import dev.systemout.jsonapi.link.Link;
import dev.systemout.jsonapi.relationship.ToManyRelationship;
import dev.systemout.jsonapi.relationship.ToOneRelationship;
import dev.systemout.jsonapi.resource.ResourceIdentifierObject;
import dev.systemout.jsonapi.resource.ResourceObject;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * A repository which saves/loads code snippets from the local {CodeStore} Core.
 */
@Injectable
class LocalSnippetRepository implements ReadSnippetsUseCase, ReadSnippetUseCase, CreateSnippetUseCase, UpdateSnippetUseCase, DeleteSnippetUseCase {

    private static final String FILTER_TAGS_PARAM = "filter[tags]";
    private static final String FILTER_LANGUAGE_PARAM = "filter[language]";
    private static final String SORT_PARAM = "sort";

    private final HttpClient client;
    private final LocalTagRepository tagRepository;
    private final LocalLanguageRepository languageRepository;

    LocalSnippetRepository(HttpClient client, LocalTagRepository tagRepository, LocalLanguageRepository languageRepository) {
        this.client = client;
        this.tagRepository = tagRepository;
        this.languageRepository = languageRepository;
    }

    @Nonnull
    @Override
    public SnippetPage getPage(
            @Nonnull String searchQuery,
            @Nonnull FilterProperties filterProperties,
            @Nonnull SortProperties sortProperties
    ) {
        String url = client.getSnippetCollectionUrl();
        var uriBuilder = UriComponentsBuilder.fromUriString(url);

        if (StringUtils.hasText(searchQuery)) {
            uriBuilder.queryParam("searchQuery", searchQuery);
        }

        filterProperties.getTags().ifPresent(tags -> {
            String tagsCsv = String.join(",", tags);
            uriBuilder.queryParam(FILTER_TAGS_PARAM, tagsCsv);
        });

        filterProperties.getLanguage().ifPresent(language -> uriBuilder.queryParam(FILTER_LANGUAGE_PARAM, language.id()));

        String sortValue = sortProperties.desc() ? "-" : "";
        sortValue += sortProperties.property().name().toLowerCase();
        uriBuilder.queryParam(SORT_PARAM, sortValue);

        url = uriBuilder.build().encode().toUri().toString();
        return getPage(url);
    }

    @Nonnull
    @Override
    public SnippetPage getPage(@Nonnull String pageUrl) {
        var document = client.getCollection(pageUrl, SnippetResource.class);
        Set<Permission> permissions = getPermissions((ResourceMetaInfo) document.getMeta());
        var items = Arrays.stream(document.getData(SnippetResource.class))
                          .map(resource -> new SnippetListItem(resource.getSelfLink(), resource.getTitle()))
                          .toList();

        String nextPageLink = document.getLinks().getHref(Link.NEXT);
        String nextPageUrl = Optional.ofNullable(nextPageLink).orElse("");
        return new SnippetPage(items, nextPageUrl, permissions);
    }

    @Nonnull
    @Override
    public Snippet readSnippet(String snippetUri) {
        SingleResourceDocument<SnippetResource> document = client.get(snippetUri, SnippetResource.class);
        return convertToSnippet(document.getData());
    }

    @Override
    public void deleteSnippet(@Nonnull String snippetUri) {
        client.delete(snippetUri);
    }

    @Override
    public Snippet create(@Nonnull NewSnippetDto snippetDto) {
        List<String> tags = Objects.requireNonNullElseGet(snippetDto.tags(), Collections::emptyList);
        List<TagResource> tagResources = createTags(tags);

        SnippetResource resource = new SnippetResource(
                snippetDto.title(),
                snippetDto.description(),
                snippetDto.code(),
                convert(snippetDto.language()),
                convert(tagResources)
        );

        var document = client.post(client.getSnippetCollectionUrl(), resource);
        return convertToSnippet(document.getData());
    }

    @Override
    public Snippet update(@Nonnull UpdatedSnippetDto snippetDto) {
        List<String> tags = Objects.requireNonNullElseGet(snippetDto.tags(), Collections::emptyList);
        List<TagResource> tagResources = createTags(tags);

        SnippetResource resource = new SnippetResource(
                snippetDto.id(),
                snippetDto.title(),
                snippetDto.description(),
                snippetDto.code(),
                convert(snippetDto.language()),
                convert(tagResources)
        );

        var document = client.patch(snippetDto.uri(), resource);
        return convertToSnippet(document.getData());
    }

    @Nonnull
    private List<TagResource> createTags(List<String> tags) {
        String url = client.getTagsCollectionUrl();
        return tags.stream()
                   .map(TagResource::new)
                   .map(resource -> client.post(url, resource))
                   .map(SingleResourceDocument::getData)
                   .toList();
    }

    private Snippet convertToSnippet(SnippetResource snippetResource) {
        String tagsUri = snippetResource.getTags().getRelatedResourceLink().getHref();
        String languageUri = snippetResource.getLanguage().getRelatedResourceLink().getHref();
        Set<Permission> permissions = getPermissions((ResourceMetaInfo) snippetResource.getMeta());
        return Snippet.builder()
                      .id(snippetResource.getId())
                      .uri(snippetResource.getSelfLink())
                      .title(snippetResource.getTitle())
                      .description(snippetResource.getDescription())
                      .code(snippetResource.getCode())
                      .tags(tagRepository.get(tagsUri))
                      .language(languageRepository.get(languageUri))
                      .created(snippetResource.getCreated())
                      .modified(snippetResource.getModified())
                      .permissions(permissions)
                      .build();
    }

    private Set<Permission> getPermissions(@Nullable ResourceMetaInfo meta) {
        if (meta == null || meta.getOperations() == null) {
            return Collections.emptySet();
        }

        return meta.getOperations()
                   .stream()
                   .map(operation -> switch (operation.name()) {
                       case "createSnippet" -> Permission.CREATE;
                       case "updateSnippet" -> Permission.UPDATE;
                       case "deleteSnippet" -> Permission.DELETE;
                       default -> null;
                   })
                   .filter(Objects::nonNull)
                   .collect(Collectors.toSet());
    }

    private ToOneRelationship<LanguageResource> convert(@Nullable Language language) {
        if (language == null) {
            return null;
        }

        var identifier = new ResourceIdentifierObject(LanguageResource.RESOURCE_TYPE, language.id());
        return new ToOneRelationship<LanguageResource>().setData(identifier);
    }

    private ToManyRelationship<TagResource> convert(@Nonnull List<TagResource> tagResources) {
        if (tagResources.isEmpty()) {
            return null;
        }

        var identifiers = tagResources.stream()
                                      .map(ResourceObject::getIdentifier)
                                      .toArray(ResourceIdentifierObject[]::new);

        return new ToManyRelationship<TagResource>().setData(identifiers);
    }
}
