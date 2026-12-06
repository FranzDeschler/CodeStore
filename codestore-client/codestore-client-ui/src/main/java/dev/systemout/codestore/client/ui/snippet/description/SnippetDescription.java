package dev.systemout.codestore.client.ui.snippet.description;

import dev.systemout.codestore.client.Injectable;
import dev.systemout.codestore.client.Snippet;
import dev.systemout.codestore.client.SnippetBuilder;
import dev.systemout.codestore.client.ui.snippet.SnippetForm;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

import javax.annotation.Nonnull;

@Injectable
public class SnippetDescription implements SnippetForm {
    @FXML
    private TextArea snippetDescription;

    @FXML
    void initialize() {
        snippetDescription.minHeightProperty().bind(snippetDescription.prefHeightProperty());
    }

    @Override
    public void setEditing(boolean editing) {
        snippetDescription.setEditable(editing);
    }

    @Override
    public void visit(@Nonnull Snippet snippet) {
        snippetDescription.setText(snippet.getDescription());
        updateHeight();
    }

    @Override
    public void visit(@Nonnull SnippetBuilder builder) {
        builder.description(snippetDescription.getText());
    }

    private void updateHeight() {
        // TODO Utils not accessible
//        double height = Utils.computeTextHeight(
//                snippetDescription.getFont(),
//                snippetDescription.getText(),
//                snippetDescription.getWidth(),
//                TextBoundsType.VISUAL
//        );
//
//        snippetDescription.setPrefHeight(height + 10);
    }
}
