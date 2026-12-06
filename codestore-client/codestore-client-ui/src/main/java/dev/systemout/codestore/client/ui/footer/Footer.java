package dev.systemout.codestore.client.ui.footer;

import dev.systemout.codestore.client.Injectable;
import dev.systemout.codestore.client.ui.DefaultBrowser;
import javafx.fxml.FXML;

/**
 * The controller of the footer of the main window.
 */
@Injectable
public class Footer {
    /**
     * Shows the {CodeStore} imprint in the default browser.
     */
    @FXML
    public void showImprint() {
        DefaultBrowser.visit("https://systemout.dev/imprint");
    }

    /**
     * Shows the {CodeStore} privacy policy in the default browser.
     */
    @FXML
    public void showPrivacy() {
        DefaultBrowser.visit("https://systemout.dev/privacy");
    }
}
