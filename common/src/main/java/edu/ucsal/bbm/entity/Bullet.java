package edu.ucsal.bbm.entity;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
public final class Bullet implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final long MAX_STEP_MILLIS = 100;

    private final UUID shooterId;
    private final float x;
    private final float y;
    private final float velocityX;
    private final float velocityY;
    private final long updatedAtMillis;

    public Bullet(UUID shooterId, float x, float y, float velocityX, float velocityY, long updatedAtMillis) {
        this.shooterId = shooterId;
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.updatedAtMillis = updatedAtMillis;
    }

    public Bullet advance(long nowMillis) {
        final var elapsedMillis = Math.max(0L, Math.min(MAX_STEP_MILLIS, nowMillis - updatedAtMillis));
        final var elapsedSeconds = elapsedMillis / 1000.0F;
        return new Bullet(
                shooterId,
                x + velocityX * elapsedSeconds,
                y + velocityY * elapsedSeconds,
                velocityX,
                velocityY,
                nowMillis);
    }

}