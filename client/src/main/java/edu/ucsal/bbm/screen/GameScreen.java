package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombTimer;
import edu.ucsal.bbm.dialog.ChatDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public final class GameScreen implements Screen {

    private static final int LARGURA = ScreenService.LARGURA;
    private static final int ALTURA = ScreenService.ALTURA;

    private final ScreenService screenManager;
    private final String nick;

    private final StackPane root;
    private final GraphicsContext graphicsContext;
    private final BattleBombTimer gameLoop;
    private final ChatDialog chatDialog;

    private Scene scene;

    // ---- dados provisorios (no futuro vem do servidor) ----
    private double anguloJogador1 = -90;   // graus, -90 = apontando para cima
    private double anguloJogador2 = 90;
    private int vidaJogador1 = 87;
    private int vidaJogador2 = 100;

    public GameScreen(ScreenService screenManager, String nick) {

        this.screenManager = screenManager;
        this.nick = nick;

        final var canvas = new Canvas(LARGURA, ALTURA);

        this.graphicsContext = canvas.getGraphicsContext2D();
        this.chatDialog = new ChatDialog(this::sendChatMessage);
        this.root = new StackPane(canvas, chatDialog);
        this.gameLoop = new BattleBombTimer(() -> draw(graphicsContext));

        StackPane.setAlignment(chatDialog, Pos.BOTTOM_LEFT);
        StackPane.setMargin(chatDialog, new Insets(0, 0, 20, 20));

    }

    @Override
    public Parent root() {
        return root;
    }

    @Override
    public void show(Scene scene) {

        this.scene = scene;

        registerKeyboard(scene);
        registerMouse(scene);

        gameLoop.start();

    }

    @Override
    public void hide() {

        gameLoop.stop();

        if (scene != null) {
            scene.setOnKeyPressed(null);
            scene.setOnMousePressed(null);
        }

    }

    private void sendChatMessage(String text) {

        // TODO: enviar o texto para o servidor (stub).
        // Provisorio: mostra a propria mensagem na tela.
        // As mensagens dos OUTROS jogadores entram com chatBox.addMessage(autor, texto).
        chatDialog.addMessage(nick, text);

    }

    private void registerKeyboard(Scene scene) {

        scene.setOnKeyPressed(event -> {

            if (chatDialog.isOpen())
                return;

            switch (event.getCode()) {

                case ENTER -> chatDialog.open();

                case W, UP -> {

                    // TODO: ir para cima

                }

                case A, LEFT -> {

                    anguloJogador1 -= 5;

                    // TODO: ir para a esquerda

                }

                case S, DOWN -> {

                    // TODO: ir para baixo

                }

                case D, RIGHT -> {

                    anguloJogador1 += 5;

                    // TODO: ir para a direita

                }

                case ESCAPE -> screenManager.showMain();

            }

        });

    }

    private void registerMouse(Scene scene) {

        scene.setOnMousePressed(event -> {

            if (chatDialog.isOpen())
                return;

            switch (event.getButton()) {

                case PRIMARY -> {

                    // TODO: atirar

                }

                case SECONDARY -> {

                    // TODO: soltar o especial

                }

            }

        });

    }

    private void draw(GraphicsContext gc) {

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, LARGURA, ALTURA);

        canhao(gc, 150, ALTURA / 2.0, anguloJogador1, Color.web("#E8A030"));
        canhao(gc, LARGURA - 150, ALTURA / 2.0, anguloJogador2, Color.LIGHTGRAY);

        barraVida(gc, 20, 20, vidaJogador1);
        barraVida(gc, LARGURA - 180, 20, vidaJogador2);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(16));
        gc.fillText(nick, 20, 55);

    }

    private void canhao(GraphicsContext gc, double x, double y, double graus, Color cor) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(graus + 90);          // 0 = cano para cima
        gc.setFill(cor);
        gc.fillRect(-20, -20, 40, 40);  // base
        gc.setFill(Color.WHITE);
        gc.fillRect(-4, -36, 8, 30);    // cano
        gc.restore();
    }

    private void barraVida(GraphicsContext gc, double x, double y, int vida) {
        gc.setFill(Color.WHITE);
        gc.fillRect(x, y, 160, 16);                     // fundo
        gc.setFill(Color.RED);
        gc.fillRect(x, y, 160 * vida / 100.0, 16);      // vida atual
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(12));
        gc.fillText(String.valueOf(vida), x + 70, y + 12);
    }

}
