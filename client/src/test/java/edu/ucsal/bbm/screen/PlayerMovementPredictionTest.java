package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.util.Position;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerMovementPredictionTest {

    @Test
    void keepsPredictedMovementWhenRemoteSnapshotIsStale() {
        final var prediction = new PlayerMovementPrediction();
        final var authoritative = new Position(150.0F, 200.0F, -90.0F);

        prediction.predict(authoritative, KeyCode.W);

        final var displayed = prediction.resolve(authoritative);

        assertEquals(150.0F, authoritative.getX());
        assertEquals(200.0F, authoritative.getY());
        assertEquals(150.0F, displayed.getX());
        assertEquals(195.0F, displayed.getY());
    }

    @Test
    void clearsPredictionAfterServerSnapshotCatchesUp() {
        final var prediction = new PlayerMovementPrediction();
        final var initial = new Position(150.0F, 200.0F, -90.0F);
        prediction.predict(initial, KeyCode.W);
        prediction.predict(initial, KeyCode.RIGHT);
        final var authoritative = new Position(155.0F, 195.0F, -90.0F);

        final var displayed = prediction.resolve(authoritative);

        assertEquals(authoritative.getX(), displayed.getX());
        assertEquals(authoritative.getY(), displayed.getY());
        assertEquals(authoritative.getAngle(), displayed.getAngle());

        final var resolved = prediction.resolve(initial);
        assertEquals(initial.getX(), resolved.getX());
        assertEquals(initial.getY(), resolved.getY());
        assertEquals(initial.getAngle(), resolved.getAngle());
    }
}
