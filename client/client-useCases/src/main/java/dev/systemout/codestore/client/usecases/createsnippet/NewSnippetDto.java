package dev.systemout.codestore.client.usecases.createsnippet;


import dev.systemout.codestore.client.Language;

import java.util.List;

public record NewSnippetDto(
        String title,
        String description,
        Language language,
        String code,
        List<String> tags
) {}
