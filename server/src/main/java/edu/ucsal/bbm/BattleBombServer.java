package edu.ucsal.bbm;

import java.rmi.registry.LocateRegistry;
import java.util.logging.Level;

public final class BattleBombServer {

    public static void main(String[] args) {

        try {

           // System.setProperty("java.rmi.server.hostname", "");

            final var registry = LocateRegistry.createRegistry(1099);

            final var battleBombChatServiceImpl = new BattleBombChatServiceImpl();
            final var battleBombPlayerServiceImpl = new BattleBombPlayerServiceImpl();
            final var battleBombServerServiceImpl = new BattleBombServerServiceImpl();

            registry.rebind("BattleBombChatService", battleBombChatServiceImpl);
            registry.rebind("BattleBombPlayerService", battleBombPlayerServiceImpl);
            registry.rebind("BattleBombServerService", battleBombServerServiceImpl);

            System.out.println("Battle Bomb server started successfully!");

        } catch (Exception e) {
            BattleBomb.LOGGER.log(Level.SEVERE, "Error starting server", e);
        }

    }

}