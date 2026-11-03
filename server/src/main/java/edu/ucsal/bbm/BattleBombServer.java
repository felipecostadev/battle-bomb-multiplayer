package edu.ucsal.bbm;

import edu.ucsal.bbm.socket.NgrokServerSocketFactory;

import java.rmi.registry.LocateRegistry;
import java.util.logging.Level;

public final class BattleBombServer {

    public static void main(String[] args) {

        try {

            System.setProperty("java.rmi.server.hostname", "0.tcp.sa.ngrok.io");

            final var ngrokPort = 11723;

            final var ngrokServerSocketFactory = new NgrokServerSocketFactory(1099);

            final var registry = LocateRegistry.createRegistry(ngrokPort, null, ngrokServerSocketFactory);

            final var battleBombChatServiceImpl = new BattleBombChatServiceImpl(ngrokPort, ngrokServerSocketFactory);
            final var battleBombPlayerServiceImpl = new BattleBombPlayerServiceImpl(ngrokPort, ngrokServerSocketFactory);
            final var battleBombServerServiceImpl = new BattleBombServerServiceImpl(ngrokPort, ngrokServerSocketFactory);

            registry.rebind("BattleBombChatService", battleBombChatServiceImpl);
            registry.rebind("BattleBombPlayerService", battleBombPlayerServiceImpl);
            registry.rebind("BattleBombServerService", battleBombServerServiceImpl);

            System.out.println("Battle Bomb server started successfully!");

        } catch (Exception e) {
            BattleBomb.LOGGER.log(Level.SEVERE, "Error starting server", e);
        }

    }

}