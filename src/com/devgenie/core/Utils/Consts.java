package com.devgenie.core.Utils;

import org.joml.Vector3f;
import org.joml.Vector4f;

public class Consts {
    public static final String TITLE = "Game";

    public static final float FOV = (float) Math.toRadians(120);
    public static final float Z_NEAR = 3f;
    public static final float Z_FAR = 1000000f;

    public static final float RUN_SPEED = 60;
    public static final float TURN_SPEED = 160;
    public static final float Gravity = -50;
    public static final float JUMP_POWER = 30;

    public static final float MOUSE_SENSETIVITY = 0.1f;
    public static final float CAMERA_STEP = 0.05F;

    public static final Vector4f DEFULAT_COLOR = new Vector4f(1.0f, 0.5f, 1.0f, 1.0f);

    public static final Vector3f AMBIENT_LIGHT = new Vector3f(0.5f, 0.5f, 0.5f);
    public static final float SPECULAR_POWER = 10F;

    public static final float RED = 0.1f;
    public static final float GREEN = 0.4f;
    public static final float BLUE = 0.2f;
}
