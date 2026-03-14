package com.devgenie.core.Entity;

import com.devgenie.core.Inputs.InputHandler;
import com.devgenie.core.Terrains.Terrain;
import com.devgenie.core.WindowManager;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import static com.devgenie.core.Utils.Consts.*;

public class Player extends Entity {

    private float currentSpeed = 0;
    private float currentTurnSpeed = 0;
    private float upwardsSpeed = 0;
    private boolean isInAir = false;

    // Constructor
    public Player(Model model, Vector3f pos, Vector3f rotation, float scale) {
        super(model, pos, rotation, scale);
    }

    // Factory method
    public static Player of(Model model, Vector3f pos, Vector3f rotation, float scale) {
        return new Player(model, pos, rotation, scale);
    }

    public void move(Terrain terrain) {
        checkInputs();
        super.incRotation(0, currentTurnSpeed * WindowManager.getFrameTimeSeconds(), 0);
        float distance = currentSpeed * WindowManager.getFrameTimeSeconds();
        float dx = (float)(distance * Math.sin(Math.toRadians(super.getRotation().y)));
        float dz = (float)(distance * Math.cos(Math.toRadians(super.getRotation().y)));
        super.incPos(dx, 0, dz);
        upwardsSpeed += Gravity * WindowManager.getFrameTimeSeconds();
        super.incPos(0, upwardsSpeed * WindowManager.getFrameTimeSeconds(), 0);

        float terrainHeight = terrain.getHeight(super.getPos().x, super.getPos().z);

        if (super.getPos().y < terrainHeight) {
            upwardsSpeed = 0;
            super.getPos().y = terrainHeight;
            isInAir = false;
        }
    }

    private void jump() {
        if (!isInAir) {
            this.upwardsSpeed = JUMP_POWER;
            isInAir = true;
        }
    }

    public void checkInputs() {
        if (InputHandler.isKeyboardButtonPressed(GLFW.GLFW_KEY_W)) {
            this.currentSpeed = RUN_SPEED;
        } else if (InputHandler.isKeyboardButtonPressed(GLFW.GLFW_KEY_S)) {
            this.currentSpeed = -RUN_SPEED;
        } else {
            this.currentSpeed = 0;
        }

        if (InputHandler.isKeyboardButtonPressed(GLFW.GLFW_KEY_D)) {
            this.currentTurnSpeed = -TURN_SPEED;
        } else if (InputHandler.isKeyboardButtonPressed(GLFW.GLFW_KEY_A)) {
            this.currentTurnSpeed = TURN_SPEED;
        } else {
            this.currentTurnSpeed = 0;
        }

        if (InputHandler.isKeyboardButtonPressed(GLFW.GLFW_KEY_SPACE)) {
            jump();
        }
    }
}
