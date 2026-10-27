package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.BattleBombTimer;
import edu.ucsal.bbm.dialog.ChatDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.IOException;

public final class GameScreen implements Screen {

    private static final int LARGURA = ScreenService.LARGURA;
    private static final int ALTURA = ScreenService.ALTURA;

    /** Largura do tanque na tela (a altura segue a proporcao da imagem). */
    private static final double TANK_SIZE = 64;

    /**
     * Ajuste de rotacao da imagem, em graus.
     * 0 = a imagem original aponta para CIMA.
     * Se ela apontar para a direita use -90 (ou 90 se estiver invertido); para baixo, 180; para a esquerda, 90.
     */
    private static final double IMAGE_ROTATION_OFFSET = 0;

    private final ScreenService screenManager;

    private final BattleBombGame battleBombGame;

    private final StackPane root;
    private final GraphicsContext graphicsContext;
    private final BattleBombTimer gameLoop;
    private final ChatDialog chatDialog;

    private final Image tankBlue = loadImage("/tank_blue.png");
    private final Image tankRed = loadImage("/tank_red.png");

    private Scene scene;

    private double xJogador1 = 150;
    private double yJogador1 = ALTURA / 2.0;
    private double anguloJogador1 = -90;

    private double anguloJogador2 = 90;
    private int vidaJogador1 = 87;
    private int vidaJogador2 = 100;

    public GameScreen(ScreenService screenManager, BattleBombGame battleBombGame) {
        this.screenManager = screenManager;
        this.battleBombGame = battleBombGame;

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
        chatDialog.addMessage("maridao", text);

    }

    private void registerKeyboard(Scene scene) {

        scene.setOnKeyPressed(event -> {

            if (chatDialog.isOpen())
                return;

            final var code = event.getCode();

            if (code == KeyCode.ENTER)
                chatDialog.open();

            if (code == KeyCode.W || code == KeyCode.UP)
                yJogador1 -= 5; // TODO: ir para cima

            if (code == KeyCode.A || code == KeyCode.LEFT)
                xJogador1 -= 5; //anguloJogador1 -= 5; // TODO: ir para a esquerda

            if (code == KeyCode.S || code == KeyCode.DOWN)
                yJogador1 += 5; // TODO: ir para baixo

            if (code == KeyCode.D || code == KeyCode.RIGHT)
                xJogador1 += 5; // TODO: ir para a direita

            if (code == KeyCode.SPACE)
                anguloJogador1 += 5; // TODO: girar o canhao para a direita)

            if (code == KeyCode.ESCAPE)
                screenManager.showMain();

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

        // jogador 1 = azul (esquerda), jogador 2 = vermelho (direita)
        canhao(gc, xJogador1, yJogador1, anguloJogador1, tankBlue, Color.web("#3A6FE8"));
        canhao(gc, LARGURA - 150, ALTURA / 2.0, anguloJogador2, tankRed, Color.web("#E83A3A"));

        barraVida(gc, 20, 20, vidaJogador1);
        barraVida(gc, LARGURA - 180, 20, vidaJogador2);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(16));
        gc.fillText("maridao", 20, 55);

    }

    private void canhao(GraphicsContext gc, double x, double y, double graus, Image image, Color fallback) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(graus + 90 + IMAGE_ROTATION_OFFSET);   // 0 = cano para cima

        if (image != null) {

            final var width = TANK_SIZE;
            final var height = TANK_SIZE * image.getHeight() / image.getWidth();

            gc.drawImage(image, -width / 2, -height / 2, width, height);

        } else {

            // imagem nao encontrada: desenha o quadrado antigo para o jogo continuar funcionando
            gc.setFill(fallback);
            gc.fillRect(-20, -20, 40, 40);  // base
            gc.setFill(Color.WHITE);
            gc.fillRect(-4, -36, 8, 30);    // cano

        }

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

    private Image loadImage(String path) {

        try (final var resourceAsStream = getClass().getResourceAsStream(path)) {

            return resourceAsStream == null ? null : new Image(resourceAsStream);

        } catch (IOException e) {
            return null;
        }

    }

}