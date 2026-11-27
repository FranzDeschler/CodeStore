package dev.systemout.codestore.core.api.languages;

import com.fasterxml.jackson.annotation.JsonGetter;
import dev.systemout.codestore.core.Language;
import dev.systemout.codestore.core.api.snippets.SnippetCollectionResource;
import dev.systemout.jsonapi.relationship.Relationship;
import dev.systemout.jsonapi.resource.ResourceObject;

import javax.annotation.Nonnull;

public class LanguageResource extends ResourceObject {
    public static final String RESOURCE_TYPE = "language";

    private String name;
    private Relationship snippets;

    LanguageResource(@Nonnull Language language) {
        super(RESOURCE_TYPE, String.valueOf(language.getId()));

        name = language.getName();
        snippets = new Relationship(SnippetCollectionResource.createLink(language));
        setSelfLink(getLink(language));
    }

    @JsonGetter("name")
    public String getName() {
        return name;
    }

    @JsonGetter("snippets")
    public Relationship getSnippets() {
        return snippets;
    }

    /**
     * @param language a programming language
     * @return the URI to the language resource with the given id.
     */
    public static String getLink(@Nonnull Language language) {
        return LanguageCollectionResource.getLink() + "/" + language.getId();
    }
}
