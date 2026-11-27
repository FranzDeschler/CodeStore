package dev.systemout.codestore.core.api.languages;

import dev.systemout.codestore.core.Language;
import dev.systemout.codestore.core.api.UriFactory;
import dev.systemout.jsonapi.document.ResourceCollectionDocument;

import javax.annotation.Nonnull;
import java.util.List;

public class LanguageCollectionResource extends ResourceCollectionDocument<LanguageResource> {
    static final String PATH = "/languages";

    LanguageCollectionResource(@Nonnull List<Language> languages) {
        super(convertToLanguageResource(languages));
    }

    /**
     * @return the URI to the language collection resource.
     */
    public static String getLink() {
        return UriFactory.createUri(PATH);
    }

    private static LanguageResource[] convertToLanguageResource(List<Language> languages) {
        return languages.stream()
                        .map(LanguageResource::new)
                        .toArray(LanguageResource[]::new);
    }
}
