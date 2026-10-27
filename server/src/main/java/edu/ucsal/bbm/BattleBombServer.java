import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.BattleBombServerServiceImpl;

import java.rmi.registry.LocateRegistry;
import java.util.logging.Level;

void main() {

    try {

        //System.setProperty("java.rmi.server.hostname", "191.234.200.119");

        final var registry = LocateRegistry.createRegistry(1099);

        final var battleBombServerServiceImpl = new BattleBombServerServiceImpl();

        registry.rebind("BattleBombServerService", battleBombServerServiceImpl);

        IO.println("Battle Bomb server started successfully!");

    } catch (Exception e) {
        BattleBomb.LOGGER.log(Level.SEVERE, "Error starting server", e);
    }

}