package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Bullet;
import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.util.Position;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;
import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;

final class ProjectileEngine {

    static final float DAMAGE_PER_HIT = 2.0F;
    static final long SHOT_COOLDOWN_MILLIS = 500;
    static final float PROJECTILE_SPEED = 480.0F;
    static final float TANK_HITBOX_RADIUS = 32.0F;
    static final float PROJECTILE_RADIUS = 6.0F;
    private static final float MUZZLE_OFFSET = TANK_HITBOX_RADIUS + PROJECTILE_RADIUS + 2.0F;

    private final Map<UUID, Long> lastShotAt = new ConcurrentHashMap<>();

    boolean shoot(BattleBombGame game, Player shooter, long nowMillis) {
        if (game.getState() != BattleBombGameState.MIDDLE_GAME
                || shooter == null
                || !shooter.isAlive()
                || shooter.getTeam() == null
                || !game.getUniqueId().equals(shooter.getGameId())
                || !game.getPlayers().contains(shooter.getUniqueId()))
            return false;

        final var previousShot = lastShotAt.get(shooter.getUniqueId());
        if (previousShot != null && nowMillis - previousShot < SHOT_COOLDOWN_MILLIS)
            return false;

        if (game.getBullets().stream().anyMatch(bullet -> shooter.getUniqueId().equals(bullet.getShooterId())))
            return false;

        final Position position = shooter.getTeam().getMapPosition();
        final var angle = Math.toRadians(position.getAngle());
        final var directionX = (float) Math.cos(angle);
        final var directionY = (float) Math.sin(angle);

        game.addBullet(new Bullet(
                shooter.getUniqueId(),
                position.getX() + directionX * MUZZLE_OFFSET,
                position.getY() + directionY * MUZZLE_OFFSET,
                directionX * PROJECTILE_SPEED,
                directionY * PROJECTILE_SPEED,
                nowMillis));
        lastShotAt.put(shooter.getUniqueId(), nowMillis);
        return true;
    }

    void tick(BattleBombGame game, PlayerLookup playerLookup, long nowMillis) throws RemoteException {
        if (game.getState() != BattleBombGameState.MIDDLE_GAME)
            return;

        for (final var bullet : game.getBullets()) {
            final var shooter = playerLookup.getPlayer(bullet.getShooterId());
            if (shooter == null || !shooter.isAlive() || shooter.getTeam() == null) {
                game.removeBullet(bullet);
                continue;
            }

            final var advanced = bullet.advance(nowMillis);
            final var target = findTarget(game, bullet.getShooterId(), shooter.getTeam().getImageId(), playerLookup);
            if (target != null && collides(advanced, target)) {
                applyDamage(target, game, nowMillis);
                game.removeBullet(bullet);
                if (game.getState() == BattleBombGameState.END_GAME)
                    return;
                continue;
            }

            if (isOutsideArena(advanced))
                game.removeBullet(bullet);
            else
                game.replaceBullet(bullet, advanced);
        }
    }

    private Player findTarget(
            BattleBombGame game,
            UUID shooterId,
            byte shooterTeamId,
            PlayerLookup playerLookup) throws RemoteException {
        for (final var playerId : game.getPlayers()) {
            if (shooterId.equals(playerId))
                continue;

            final var player = playerLookup.getPlayer(playerId);
            if (player != null && player.isAlive() && player.getTeam() != null
                    && player.getTeam().getImageId() != shooterTeamId)
                return player;
        }
        return null;
    }

    private boolean collides(Bullet bullet, Player player) {
        final var position = player.getTeam().getMapPosition();
        final var collisionRadius = TANK_HITBOX_RADIUS + PROJECTILE_RADIUS;
        return Math.abs(bullet.getX() - position.getX()) <= collisionRadius
                && Math.abs(bullet.getY() - position.getY()) <= collisionRadius;
    }

    private void applyDamage(Player target, BattleBombGame game, long nowMillis) {
        final var remainingHealth = Math.max(0.0F, target.getHealth() - DAMAGE_PER_HIT);
        target.setHealth(remainingHealth);
        if (remainingHealth <= 0.0F) {
            target.die();
            game.setState(BattleBombGameState.END_GAME);
            game.setDurationTime(Math.max(0, nowMillis - game.getStartTime()));
            game.clearBullets();
        }
    }

    private boolean isOutsideArena(Bullet bullet) {
        return bullet.getX() < 0 || bullet.getX() > SCREEN_WIDTH
                || bullet.getY() < 0 || bullet.getY() > SCREEN_HEIGHT;
    }

    @FunctionalInterface
    interface PlayerLookup {
        Player getPlayer(UUID playerId) throws RemoteException;
    }
}
