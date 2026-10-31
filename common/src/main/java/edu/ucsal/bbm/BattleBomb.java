package edu.ucsal.bbm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.logging.Logger;

public final class BattleBomb {

    public static final Logger LOGGER = Logger.getLogger(BattleBomb.class.getName());

    public static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .create();

    public static final int SCREEN_WIDTH = 1280;
    public static final int SCREEN_HEIGHT = 720;

}