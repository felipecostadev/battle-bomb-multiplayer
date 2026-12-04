package edu.ucsal.bbm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.logging.Logger;

public final class BattleBomb {

    public static final boolean USING_NGROK = false;

    public static final int SCREEN_WIDTH = 1280;
    public static final int SCREEN_HEIGHT = 720;

    public static final int INTERNAL_PORT = 1099;
    public static final int EXTERNAL_PORT = 23313;

    public static final String INTERNAL_ADDRESS = "10.8.185.6";
    public static final String EXTERNAL_ADDRESS = "0.tcp.sa.ngrok.io";

    public static final Logger LOGGER = Logger.getLogger(BattleBomb.class.getName());

    public static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .create();

}