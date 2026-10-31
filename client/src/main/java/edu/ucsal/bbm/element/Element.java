package edu.ucsal.bbm.element;

import edu.ucsal.bbm.BattleBomb;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.awt.*;
import java.io.IOException;
import java.util.logging.Level;

public final class Element {

    public static final String BACKGROUND = "-fx-background-color: black;";

    private static final String FONT_FAMILY = "Monospaced";

    private static final Color DESTAQUE = Color.web("#D30100");

    public static Label createText(String text, int size) {

        final var label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, size));
        label.setTextFill(Color.WHITE);
        label.setWrapText(true);

        return label;

    }

    public static Button createButton(String text, Runnable action) {

        final var button = new Button(text);
        button.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 28));
        button.setTextFill(Color.WHITE);
        button.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        button.setOnMouseEntered(event -> button.setTextFill(DESTAQUE));
        button.setOnMouseExited(event -> button.setTextFill(Color.WHITE));
        button.setOnAction(event -> action.run());

        return button;

    }

    public static TextField createField(String promptText, int maxLength) {

        final var field = new TextField();
        field.setPromptText(promptText);
        field.setMaxWidth(420);
        field.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 24));
        field.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-prompt-text-fill: gray; -fx-border-color: white; -fx-border-width: 2; -fx-highlight-fill: #D30100; -fx-highlight-text-fill: black;");
        field.setTextFormatter(new TextFormatter<String>(change -> change.getControlNewText().length() <= maxLength ? change : null));

        return field;

    }

    public static javafx.scene.image.Image loadImage(String path) {

        try (final var resourceAsStream = Element.class.getResourceAsStream(path)) {

            return resourceAsStream == null ? null : new javafx.scene.image.Image(resourceAsStream);

        } catch (IOException e) {
            BattleBomb.LOGGER.log(Level.SEVERE, "Error.", e);
            return null;
        }

    }

}