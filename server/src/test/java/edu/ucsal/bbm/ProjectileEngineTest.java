package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.team.Team;
import edu.ucsal.bbm.util.Position;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectileEngineTest {

    @Test
    void projectileDamagesOnlyTheOpposingPlayerAndHonorsCooldown() throws Exception {
        final var setup = gameWithTwoPlayers(10.0F);
        final var engine = new ProjectileEngine();
        final var now = System.currentTimeMillis();

        assertTrue(engine.shoot(setup.game(), setup.shooter(), now));
        assertDoesNotThrow(setup.game()::toJson);
        assertFalse(engine.shoot(setup.game(), setup.shooter(), now + 100),
                "a tank cannot have multiple active projectiles");

        setup.game().clearBullets();
        assertFalse(engine.shoot(setup.game(), setup.shooter(), now + 499),
                "the 500ms cooldown still applies after a projectile disappears");
        assertTrue(engine.shoot(setup.game(), setup.shooter(), now + 500));

        tickUntilBulletRemoved(engine, setup, now + 520);

        assertEquals(10.0F, setup.shooter().getHealth());
        assertEquals(8.0F, setup.target().getHealth());
        assertTrue(setup.game().getBullets().isEmpty());
        assertEquals(BattleBombGameState.MIDDLE_GAME, setup.game().getState());
    }

    @Test
    void lethalHitEndsGameAndClearsRemainingProjectiles() throws Exception {
        final var setup = gameWithTwoPlayers(2.0F);
        final var engine = new ProjectileEngine();
        final var now = System.currentTimeMillis();

        assertTrue(engine.shoot(setup.game(), setup.shooter(), now));
        tickUntilBulletRemoved(engine, setup, now + 20);

        assertEquals(0.0F, setup.target().getHealth());
        assertEquals(BattleBombGameState.END_GAME, setup.game().getState());
        assertTrue(setup.game().getDurationTime() >= 0);
        assertTrue(setup.game().getBullets().isEmpty());
        assertFalse(engine.shoot(setup.game(), setup.shooter(), now + 1000));
    }

    private static Setup gameWithTwoPlayers(float targetHealth) {
        final var game = new BattleBombGame();
        final var shooter = new Player(game.getUniqueId(), UUID.randomUUID(), "Atirador");
        shooter.setHealth(10.0F);
        final var target = new Player(game.getUniqueId(), UUID.randomUUID(), "Alvo");
        target.setHealth(targetHealth);
        game.addPlayer(shooter);
        game.addPlayer(target);
        game.start();

        setPosition(shooter.getTeam(), 100.0F, 300.0F, 0.0F);
        setPosition(target.getTeam(), 200.0F, 300.0F, 0.0F);

        return new Setup(game, shooter, target, Map.of(shooter.getUniqueId(), shooter, target.getUniqueId(), target));
    }

    private static void setPosition(Team team, float x, float y, float angle) {
        final Position position = team.getMapPosition();
        position.setX(x);
        position.setY(y);
        position.setAngle(angle);
    }

    private static void tickUntilBulletRemoved(ProjectileEngine engine, Setup setup, long startMillis) throws Exception {
        var now = startMillis;
        for (var tick = 0; tick < 100 && !setup.game().getBullets().isEmpty(); tick++) {
            engine.tick(setup.game(), setup.players()::get, now);
            now += 20;
        }
    }

    private record Setup(
            BattleBombGame game,
            Player shooter,
            Player target,
            Map<UUID, Player> players) {
    }
}
