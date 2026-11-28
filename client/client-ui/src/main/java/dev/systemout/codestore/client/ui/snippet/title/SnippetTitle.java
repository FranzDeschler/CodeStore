package dev.systemout.codestore.client.ui.snippet.title;

import dev.systemout.codestore.client.Injectable;
import dev.systemout.codestore.client.Snippet;
import dev.systemout.codestore.client.SnippetBuilder;
import dev.systemout.codestore.client.ui.snippet.SnippetForm;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import javax.annotation.Nonnull;

@Injectable
public class SnippetTitle implements SnippetForm {
    @FXML
    private TextField snippetTitle;

    @Override
    public void setEditing(boolean editing) {
        snippetTitle.setEditable(editing);
    }

    @Override
    public void visit(@Nonnull Snippet snippet) {
        snippetTitle.setText(snippet.getTitle());
    }

    @Override
    public void visit(@Nonnull SnippetBuilder builder) {
        builder.title(snippetTitle.getText());
    }
}
