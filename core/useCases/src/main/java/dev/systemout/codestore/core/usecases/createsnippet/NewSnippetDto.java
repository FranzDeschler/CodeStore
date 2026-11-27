package dev.systemout.codestore.core.usecases.createsnippet;

import dev.systemout.codestore.core.Language;

import java.util.List;

public record NewSnippetDto(
        Language language,
        String title,
        String code,
        List<String> tags,
        String description
) {}
