package com.devgenie.tests;

import com.devgenie.core.EngineManager;
import com.devgenie.core.ISceneLogic;
import com.devgenie.core.WindowManager;
import com.devgenie.core.Utils.Consts;


public class Launcher {
    private static WindowManager window;
    private static ISceneLogic game;

    public static void main(String[] args) throws Exception {
        window = new WindowManager(Consts.TITLE, 1920, 1080, true, true);
        EngineManager engine = new EngineManager();
        game = new Scene();

        try
        {
            engine.start();
        } catch (Exception e)
        {
            e.printStackTrace();
        }

    }

    public static WindowManager getWindow() {
        return window;
    }

    public static ISceneLogic getGame() {
        return game;
    }
}
