package com.devgenie.core;

import com.devgenie.core.Inputs.MouseInput;
import com.devgenie.core.Utils.Consts;
import com.devgenie.tests.Launcher;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;

public class EngineManager {
    public static final long NANO_SECOND = 1000000000L;
    public static float FRAMERATE = 1000;

    private static int fps;
    private static float frametime = 1.0f / FRAMERATE;

    private boolean isRunning;

    private WindowManager window;
    private GLFWErrorCallback errorCallback;
    private ISceneLogic gameLogic;
    private static MouseInput mouseInput;

    private void init() throws Exception
    {
        GLFW.glfwSetErrorCallback(errorCallback = GLFWErrorCallback.createPrint(System.err));
        window = Launcher.getWindow();
        gameLogic = Launcher.getGame();
        window.init();
        mouseInput = new MouseInput();
        mouseInput.init();
        gameLogic.init();
        FRAMERATE = window.getRefreshRate();
        frametime = 1.0f / FRAMERATE;
    }

    public void start() throws Exception
    {
        init();
        if(isRunning)
        {
            return;
        }
        run();
    }

    public void run() throws Exception
    {
        this.isRunning = true;
        int frames = 0;
        long frameCounter = 0;
        long lastTime = System.nanoTime();
        double unprocessedTime = 0;

        while (isRunning)
        {
            boolean render = false;
            long startTime = System.nanoTime();
            long passedTime = startTime - lastTime;
            lastTime = startTime;

            unprocessedTime += passedTime / (double) NANO_SECOND;
            frameCounter += passedTime;

            input();

            while (unprocessedTime > frametime)
            {
                render = true;
                unprocessedTime -= frametime;

                if (window.windowShouldClose())
                {
                    stop();
                }

                if (frameCounter >= NANO_SECOND)
                {
                    setFps(frames);
                    window.setTitle(String.format("%s: %d", Consts.TITLE, getFps()));
                    frames = 0;
                    frameCounter = 0;
                }
            }

            if (render)
            {
                update(frametime);
                render();
                frames++;
            }
        }
        cleanup();
    }
    private void stop() {
        if (!isRunning)
            return;
        isRunning = false;
    }
    private void input() {
        mouseInput.input();
        gameLogic.input();
    }
    private void render() throws Exception {
        window.update();
        gameLogic.render();
    }
    private void update(float interval) {
        gameLogic.update(interval, mouseInput);
    }
    private void cleanup()
    {
        window.cleanup();
        gameLogic.cleanup();
        errorCallback.free();
        GLFW.glfwTerminate();
    }
    private static int getFps() {
        return fps;
    }
    public static void setFps(int fps)
    {
        EngineManager.fps = fps;
    }

    public static MouseInput getMouseInput() {
        return mouseInput;
    }
}
