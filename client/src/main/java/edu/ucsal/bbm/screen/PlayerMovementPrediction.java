package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.util.Position;
import javafx.scene.input.KeyCode;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

final class PlayerMovementPrediction {

    private final AtomicReference<Position> predictedPosition = new AtomicReference<>();

    void predict(Position authoritativePosition, KeyCode code) {
        predict(authoritativePosition, List.of(code));
    }

    void predict(Position authoritativePosition, Collection<KeyCode> codes) {

        final var current = predictedPosition.get();
        final var source = current == null ? authoritativePosition : current;
        final var next = new Position(source.getX(), source.getY(), source.getAngle());

        for (final var code : codes)
            PlayerCommandDispatcher.applyMovement(next, code);

        predictedPosition.set(next);
    }

    Position resolve(Position authoritativePosition) {

        final var predicted = predictedPosition.get();

        if (predicted == null)
            return authoritativePosition;

        if (samePosition(predicted, authoritativePosition)) {
            predictedPosition.compareAndSet(predicted, null);
            return authoritativePosition;
        }

        return predicted;
    }

    void clear() {
        predictedPosition.set(null);
    }

    private boolean samePosition(Position first, Position second) {
        return first.getX() == second.getX()
                && first.getY() == second.getY()
                && first.getAngle() == second.getAngle();
    }

}