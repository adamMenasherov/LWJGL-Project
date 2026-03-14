package com.devgenie.core.Inputs;

import com.devgenie.core.WindowManager;
import com.devgenie.tests.Launcher;
import org.joml.Vector2d;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

public class MouseInput {

    private final WindowManager win;
    private final long window;
    private final Vector2d previousPos, currentPos;
    private final Vector2f displayVec, currentScrollPos;
    private final float MOUSE_MOVEMENT_VEL = 0.5F;
    private float X_POS_OFFSET = 0, Y_POS_OFFSET = 0;
    private float X_SCROLL_OFFSET = 0, Y_SCROLL_OFFSET = 0;
    private boolean inWindow = false, leftButtonPress = false, rightButtonPress = false;

    public MouseInput() {
        previousPos = new Vector2d(-1, -1);
        currentPos = new Vector2d(0, 0);
        currentScrollPos = new Vector2f(0, 0);
        displayVec = new Vector2f();
        win = Launcher.getWindow();
        window = Launcher.getWindow().getWindow();
    }

    public void init() {
        GLFW.glfwSetCursorPosCallback(window, (window, xpos, ypos) -> {
            X_POS_OFFSET = (float)(xpos - currentPos.x);
            Y_POS_OFFSET = (float)(ypos - currentPos.y);

            currentPos.x = xpos;
            currentPos.y = ypos;
        });

        GLFW.glfwSetCursorEnterCallback(window, (window, entered) -> {
            inWindow = entered;
        });

        GLFW.glfwSetMouseButtonCallback(window, (window, button, action, mode) -> {
            leftButtonPress = button == GLFW.GLFW_MOUSE_BUTTON_1 && action == GLFW.GLFW_PRESS;
            rightButtonPress = button == GLFW.GLFW_MOUSE_BUTTON_2 && action == GLFW.GLFW_PRESS;
        });

        GLFW.glfwSetScrollCallback(window, (windowHandle, xOffset, yOffset) -> {
            X_SCROLL_OFFSET = (float)xOffset;
            Y_SCROLL_OFFSET = (float)yOffset;

            currentScrollPos.x += xOffset;
            currentScrollPos.y += yOffset;
        });

        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);
    }

    public void input() {
        displayVec.x = displayVec.y = 0;

        // Check if mouse is at the edges for continuous rotation
        // Take delta in position only if not at the edges (to avoid double rotation)

        double x = currentPos.x - previousPos.x;
        double y = currentPos.y - previousPos.y;

        if (x != 0) {
            displayVec.y += (float) x; // Adjust sensitivity as needed

            if (y != 0) {
                displayVec.x += (float) y; // Adjust sensitivity as needed
            }
        }

        // Updating the positions
        previousPos.x = currentPos.x;
        previousPos.y = currentPos.y;

    }

    public boolean isRightButtonPress () {
        return rightButtonPress;
    }

    public boolean isLeftButtonPress () {
        return leftButtonPress;
    }

    public Vector2f getDisplayVec () {
        return displayVec;
    }

    public Vector2d getCurrentPos() {
        return currentPos;
    }

    public Vector2f getCurrentScrollPos() {
        return currentScrollPos;
    }

    public float dy()
    {
        return (float)(currentPos.y - previousPos.y);
    }

    public float getX_POS_OFFSET() {
        return X_POS_OFFSET;
    }

    public float getY_POS_OFFSET() {
        return Y_POS_OFFSET;
    }

    public void setY_POS_OFFSET(float y_POS_OFFSET) {
        Y_POS_OFFSET = y_POS_OFFSET;
    }

    public void setX_POS_OFFSET(float x_POS_OFFSET) {
        X_POS_OFFSET = x_POS_OFFSET;
    }

    public float getX_SCROLL_OFFSET() {
        return X_SCROLL_OFFSET;
    }

    public void setX_SCROLL_OFFSET(float x_SCROLL_OFFSET) {
        X_SCROLL_OFFSET = x_SCROLL_OFFSET;
    }

    public float getY_SCROLL_OFFSET() {
        return Y_SCROLL_OFFSET;
    }

    public void setY_SCROLL_OFFSET(float y_SCROLL_OFFSET) {
        Y_SCROLL_OFFSET = y_SCROLL_OFFSET;
    }

}