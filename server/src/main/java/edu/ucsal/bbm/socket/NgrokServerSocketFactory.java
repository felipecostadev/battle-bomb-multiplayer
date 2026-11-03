package edu.ucsal.bbm.socket;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.server.RMIServerSocketFactory;

public final class NgrokServerSocketFactory implements RMIServerSocketFactory {

    private final int port;

    public NgrokServerSocketFactory(int port) {
        this.port = port;
    }

    @Override
    public ServerSocket createServerSocket(int port) throws IOException {
        return new ServerSocket(this.port);
    }

}