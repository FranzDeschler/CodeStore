package dev.systemout.codestore.core.api.root;

import com.fasterxml.jackson.annotation.JsonGetter;
import dev.systemout.codestore.core.api.UriFactory;
import dev.systemout.codestore.core.api.languages.LanguageCollectionResource;
import dev.systemout.codestore.core.api.snippets.SnippetCollectionResource;
import dev.systemout.codestore.core.api.tags.TagCollectionResource;
import dev.systemout.jsonapi.relationship.Relationship;
import dev.systemout.jsonapi.resource.ResourceObject;

/**
 * Represents the root resource of the {CodeStore} Core API.
 */
class RootResource extends ResourceObject {
    private static final String API_VERSION = "1.0";

    RootResource() {
        super("core", "1");
        setSelfLink(UriFactory.createUri(""));
    }

    @JsonGetter("name")
    String getName() {
        return "{CodeStore} Core";
    }

    @JsonGetter("apiVersion")
    String getApiVersion() {
        return API_VERSION;
    }

    @JsonGetter("apiVersionHeader")
    String getApiVersionHeader() {
        return "X-API-Version";
    }

    @JsonGetter("documentation")
    String getDocumentationUrl() {
        return "https://codestore.cloud/api-documentation";
    }

    @JsonGetter("snippets")
    Relationship getSnippets() {
        return new Relationship(SnippetCollectionResource.createLink());
    }

    @JsonGetter("languages")
    Relationship getLanguages() {
        return new Relationship(LanguageCollectionResource.getLink());
    }

    @JsonGetter("tags")
    Relationship getTags() {
        return new Relationship(TagCollectionResource.createLink());
    }
}
