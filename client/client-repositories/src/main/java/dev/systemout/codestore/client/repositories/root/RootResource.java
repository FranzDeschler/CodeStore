package dev.systemout.codestore.client.repositories.root;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.systemout.jsonapi.relationship.Relationship;
import dev.systemout.jsonapi.resource.ResourceObject;

/**
 * Represents the root resource of the {CodeStore} Core API.
 */
public class RootResource extends ResourceObject {
    public static final String RESOURCE_TYPE = "core";

    private String snippetsUrl;
    private String languagesUrl;
    private String tagsUrl;

    @JsonCreator
    RootResource(
            @JsonProperty("snippets") Relationship snippetsRelationship,
            @JsonProperty("languages") Relationship languagesRelationship,
            @JsonProperty("tags") Relationship tagsRelationship
    ) {
        super(RESOURCE_TYPE);
        this.snippetsUrl = snippetsRelationship.getRelatedResourceLink().getHref();
        this.languagesUrl = languagesRelationship.getRelatedResourceLink().getHref();
        this.tagsUrl = tagsRelationship.getRelatedResourceLink().getHref();
    }

    public String getSnippetsUrl() {
        return snippetsUrl;
    }

    public String getLanguagesUrl() {
        return languagesUrl;
    }

    public String getTagsUrl() {
        return tagsUrl;
    }
}
