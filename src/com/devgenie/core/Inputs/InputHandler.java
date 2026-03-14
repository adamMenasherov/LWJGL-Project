package com.devgenie.core.Inputs;

import com.devgenie.tests.Launcher;
import org.lwjgl.glfw.GLFW;

public class InputHandler {
    public static boolean isKeyboardButtonPressed(int keycode)
    {
        return GLFW.glfwGetKey(Launcher.getWindow().getWindow(), keycode) == GLFW.GLFW_PRESS;
    }
    public static boolean isMouseButtonPressed(int keycode)
    {
        return GLFW.glfwGetMouseButton(Launcher.getWindow().getWindow(), keycode) == GLFW.GLFW_PRESS;
    }
}
