package edu.ucsal.bbm.socket;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.server.RMIServerSocketFactory;

import static edu.ucsal.bbm.BattleBomb.INTERNAL_PORT;

public final class NgrokServerSocketFactory implements RMIServerSocketFactory {

    @Override
    public ServerSocket createServerSocket(int port) throws IOException {
        return new ServerSocket(INTERNAL_PORT);
    }

}