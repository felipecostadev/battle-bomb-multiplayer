package edu.ucsal.bbm.dialog;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
import lombok.Getter;

import java.util.function.Consumer;

public final class ChatDialog extends VBox {

    private final VBox messages = new VBox(4);
    private final HBox inputRow = new HBox(8);

    private final ScrollPane history = new ScrollPane(messages);

    private final TextField field = new TextField();

    private final PauseTransition fadeTimer = new PauseTransition(Duration.seconds(5));

    private final Consumer<String> onSend;

    @Getter
    private boolean open;

    public ChatDialog(Consumer<String> onSend) {
        this.onSend = onSend;

        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setPrefWidth(460);
        setMouseTransparent(true);

        buildHistory();
        buildInputRow();

        getChildren().addAll(history, inputRow);

        setHistoryVisible(false);
        setInputVisible(false);

        fadeTimer.setOnFinished(ignore -> {

            if (!open)
                setHistoryVisible(false);

        });

    }

    public boolean isOpen() {
        return open;
    }

    public void open() {

        open = true;

        fadeTimer.stop();

        setMouseTransparent(false);
        setHistoryVisible(true);
        setInputVisible(true);

        field.clear();
        field.requestFocus();

    }

    public void close() {

        open = false;

        field.clear();
        setInputVisible(false);
        setMouseTransparent(true);

        final var parent = getParent();

        if (parent != null)
            parent.requestFocus();

        fadeTimer.playFromStart();

    }

    public void addMessage(String author, String text) {

        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> addMessage(author, text));
            return;
        }

        final var authorText = new Text(author + ": ");
        authorText.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
        authorText.setFill(Color.web("#D8E37A"));

        final var messageText = new Text(text);
        messageText.setFont(Font.font("SansSerif", 16));
        messageText.setFill(Color.WHITE);

        final var textFlow = new TextFlow(authorText, messageText);
        textFlow.setMaxWidth(430);

        final var children = messages.getChildren();
        children.add(textFlow);

        if (children.size() > 100)
            children.removeFirst();

        if (!open) {
            setHistoryVisible(true);

            fadeTimer.playFromStart();
        }

    }

    private void submit() {

        final var text = field.getText().trim();

        if (!text.isEmpty())
            onSend.accept(text);

        close();

    }

    private void buildHistory() {

        messages.setPadding(new Insets(10));

        history.setPrefHeight(220);
        history.setFitToWidth(true);
        history.setHbarPolicy(ScrollBarPolicy.NEVER);
        history.setVbarPolicy(ScrollBarPolicy.NEVER);
        history.setFocusTraversable(false);
        history.setStyle("-fx-background: transparent; -fx-background-color: rgba(60,80,95,0.60); -fx-border-color: rgba(255,255,255,0.25); -fx-border-width: 1;");

        messages.heightProperty().addListener((obs, old, now) -> Platform.runLater(() -> history.setVvalue(1.0)));

    }

    private void buildInputRow() {

        final var prompt = new Label("Mensagem:");

        prompt.setFont(Font.font("SansSerif", 16));
        prompt.setTextFill(Color.web("#8FC1D4"));

        field.setFont(Font.font("SansSerif", 16));
        field.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-highlight-fill: #8FC1D4; -fx-highlight-text-fill: black;");
        field.setTextFormatter(new TextFormatter<String>(change -> change.getControlNewText().length() <= 120 ? change : null));

        field.setOnKeyPressed(event -> {

            final var code = event.getCode();

            switch (code) {

                case ENTER -> {
                    submit();
                    event.consume();
                }

                case ESCAPE -> {
                    close();
                    event.consume();
                }

            }

        });

        HBox.setHgrow(field, Priority.ALWAYS);

        inputRow.setAlignment(Pos.CENTER_LEFT);
        inputRow.setPadding(new Insets(8, 10, 8, 10));
        inputRow.setStyle("-fx-background-color: rgba(85,110,125,0.80); -fx-border-color: rgba(255,255,255,0.25); -fx-border-width: 1;");
        inputRow.getChildren().addAll(prompt, field);

    }

    private void setHistoryVisible(boolean visible) {

        history.setVisible(visible);
        history.setManaged(visible);

        if (visible)
            Platform.runLater(() -> history.setVvalue(1.0));

    }

    private void setInputVisible(boolean visible) {

        inputRow.setVisible(visible);
        inputRow.setManaged(visible);

    }

}