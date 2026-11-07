package edu.ucsal.bbm;

import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static edu.ucsal.bbm.BattleBomb.*;

@SuppressWarnings("unchecked")
public final class BattleBombServices {

    private static Registry registry;

    private static final Map<String, Remote> services = new ConcurrentHashMap<>();

    private static synchronized Registry getRegistry() throws Exception {

        if (registry == null)
            registry = LocateRegistry.getRegistry(USING_NGROK ? EXTERNAL_ADDRESS : INTERNAL_ADDRESS, USING_NGROK ? EXTERNAL_PORT : INTERNAL_PORT);

        return registry;

    }

    private static synchronized <T extends Remote> T getService(String name) throws Exception {

        var service = services.get(name);

        if (service == null) {
            service = getRegistry().lookup(name);

            services.put(name, service);
        }

        return (T) service;

    }

    public static synchronized BattleBombChatService chatService() throws Exception {
        return getService("BattleBombChatService");
    }

    public static synchronized BattleBombPlayerService playerService() throws Exception {
        return getService("BattleBombPlayerService");
    }

    public static synchronized BattleBombServerService serverService() throws Exception {
        return getService("BattleBombServerService");
    }

}