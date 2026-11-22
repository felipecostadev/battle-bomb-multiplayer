package edu.ucsal.bbm;

import edu.ucsal.bbm.socket.NgrokServerSocketFactory;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Level;

import static edu.ucsal.bbm.BattleBomb.*;

public final class BattleBombServer {

    public static void main(String[] args) {

        try {

            Registry registry;

            BattleBombChatServiceImpl battleBombChatServiceImpl;
            BattleBombPlayerServiceImpl battleBombPlayerServiceImpl;
            BattleBombServerServiceImpl battleBombServerServiceImpl;

            System.setProperty("java.rmi.server.hostname", USING_NGROK ? EXTERNAL_ADDRESS : INTERNAL_ADDRESS);

            if (USING_NGROK) {

                final var ngrokServerSocketFactory = new NgrokServerSocketFactory();

                registry = LocateRegistry.createRegistry(EXTERNAL_PORT, null, ngrokServerSocketFactory);

                battleBombChatServiceImpl = new BattleBombChatServiceImpl(ngrokServerSocketFactory);
                battleBombPlayerServiceImpl = new BattleBombPlayerServiceImpl(ngrokServerSocketFactory);
                battleBombServerServiceImpl = new BattleBombServerServiceImpl(
                        battleBombPlayerServiceImpl, ngrokServerSocketFactory);

            } else {

                registry = LocateRegistry.createRegistry(INTERNAL_PORT);

                battleBombChatServiceImpl = new BattleBombChatServiceImpl();
                battleBombPlayerServiceImpl = new BattleBombPlayerServiceImpl();
                battleBombServerServiceImpl = new BattleBombServerServiceImpl(battleBombPlayerServiceImpl);

            }

            registry.rebind("BattleBombChatService", battleBombChatServiceImpl);
            registry.rebind("BattleBombPlayerService", battleBombPlayerServiceImpl);
            registry.rebind("BattleBombServerService", battleBombServerServiceImpl);

            System.out.println("Battle Bomb server started successfully!");

        } catch (Exception e) {
            BattleBomb.LOGGER.log(Level.SEVERE, "Error starting server", e);
        }

    }

}