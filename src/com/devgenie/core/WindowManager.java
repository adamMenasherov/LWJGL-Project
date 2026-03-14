package com.devgenie.core;

import com.devgenie.core.Utils.Consts;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

public class WindowManager {
    private final String title;
    private static int SCREEN_WIDTH, SCREEN_HEIGHT;
    private int width, height, posX, posY;
    private long window;

    private int temp_width, temp_height;

    private boolean resize, vSync;
    private final Matrix4f projectMatrix;
    private final Vector3f screenColor = new Vector3f(0,0,0);

    private boolean isFullScreen;
    private int refreshRate;
    private static long lastFrameTime = 0;
    private static float delta;

    // Store framebuffer callback for reuse
    private GLFWFramebufferSizeCallbackI fbCallback;

    public WindowManager(String title, int width, int height, boolean vSync, boolean fullScreen) {
        this.title = title;
        this.width = width;
        this.height = height;
        this.vSync = vSync;
        this.projectMatrix = new Matrix4f();
        this.isFullScreen = fullScreen;
    }

    public void init() {
        // GLFW init and window hints
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new IllegalStateException("Unable to initialize GLFW");

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 2);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GL_TRUE);

        boolean maximised = false;
        if (width <= 0 || height <= 0) {
            width = height = 100;
            glfwWindowHint(GLFW_MAXIMIZED, GLFW_TRUE);
            maximised = true;
        }

        // Create window
        window = glfwCreateWindow(width, height, title, MemoryUtil.NULL, MemoryUtil.NULL);
        if (window == MemoryUtil.NULL) throw new RuntimeException("Failed to create GLFW window");

        // Framebuffer callback
        fbCallback = (win, fbW, fbH) -> {
            if (fbW <= 0 || fbH <= 0) return;
            this.width = fbW;
            this.height = fbH;
            this.resize = true;
            glViewport(0, 0, fbW, fbH);
            updateProjectionMatrix();
        };
        glfwSetFramebufferSizeCallback(window, fbCallback);

        // Key callbacks
        glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_F11 && action == GLFW_RELEASE) toggleFullScreen();
            if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE) glfwSetWindowShouldClose(window, true);
        });

        // Center or maximize
        GLFWVidMode vidMode = glfwGetVideoMode(glfwGetPrimaryMonitor());
        SCREEN_WIDTH = vidMode.width();
        SCREEN_HEIGHT = vidMode.height();
        refreshRate = vidMode.refreshRate();
        if (maximised) {
            glfwMaximizeWindow(window);
        } else {
            glfwSetWindowPos(window, (SCREEN_WIDTH - width) / 2, (SCREEN_HEIGHT - height) / 2);
        }

        // Context and GL
        glfwMakeContextCurrent(window);
        glfwSwapInterval(0);
        if (vSync) glfwSwapInterval(10);
        glfwShowWindow(window);
        GL.createCapabilities();

        // Seed initial viewport/projection with real framebuffer size
        glfwPollEvents();
        try ( MemoryStack stack = MemoryStack.stackPush() ) {
            IntBuffer fbw = stack.mallocInt(1);
            IntBuffer fbh = stack.mallocInt(1);
            glfwGetFramebufferSize(window, fbw, fbh);
            fbCallback.invoke(window, fbw.get(0), fbh.get(0));
        }

        setClearColor(0.7647f, 0.8667f, 0.9098f, 0.4f);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_STENCIL_TEST);

        if (isFullScreen) {
            toggleFullScreen();
        }
    }

    public void update() {
        long currentFrameTime = getCurrentTime();
        delta = (currentFrameTime - lastFrameTime) / 1000f;
        lastFrameTime = currentFrameTime;
        glfwSwapBuffers(window);
        glfwPollEvents();
    }

    public void cleanup() {
        glfwDestroyWindow(window);
    }

    public void toggleFullScreen() {
        if (isFullScreen) {
            // Save windowed state
            IntBuffer xpos = BufferUtils.createIntBuffer(1);
            IntBuffer ypos = BufferUtils.createIntBuffer(1);
            IntBuffer w = BufferUtils.createIntBuffer(1);
            IntBuffer h = BufferUtils.createIntBuffer(1);
            glfwGetWindowPos(window, xpos, ypos);
            glfwGetWindowSize(window, w, h);
            posX = xpos.get(0);
            posY = ypos.get(0);
            temp_width = w.get(0);
            temp_height = h.get(0);
            // Switch to fullscreen
            glfwSetWindowMonitor(window, glfwGetPrimaryMonitor(), 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT, refreshRate);
            // Process events so resize callback fires
            glfwPollEvents();
        } else {
            // Switch back to windowed
            glfwSetWindowMonitor(window, 0, posX, posY, temp_width, temp_height, GLFW_DONT_CARE);
            glfwPollEvents();
        }
        isFullScreen = !isFullScreen;
    }

    public Matrix4f updateProjectionMatrix() {
        float aspectRatio = (float) width / height;
        return projectMatrix.setPerspective(Consts.FOV, aspectRatio, Consts.Z_NEAR, Consts.Z_FAR);
    }

    public void setClearColor(float r, float g, float b, float a) {
        screenColor.x = r;
        screenColor.y = g;
        screenColor.z = b;
        GL11.glClearColor(r, g, b, a);
    }

    public Vector3f getClearColor() {
        return screenColor;
    }

    public boolean windowShouldClose() {
        return glfwWindowShouldClose(window);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        glfwSetWindowTitle(window, title);
    }

    public Matrix4f getProjectMatrix() {
        return projectMatrix;
    }

    public boolean isResize() {
        return resize;
    }

    public void setResize(boolean b) {
        resize = b;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public long getWindow() {
        return window;
    }

    public void setWindow(long window) {
        this.window = window;
    }

    public static int getScreenWidth() {
        return SCREEN_WIDTH;
    }

    public static int getScreenHeight() {
        return SCREEN_HEIGHT;
    }

    private static long getCurrentTime() {
        return glfwGetTimerValue() * 1000 / glfwGetTimerFrequency();
    }

    public static float getFrameTimeSeconds() {
        return delta;
    }

    public int getRefreshRate() {
        return refreshRate;
    }
}
