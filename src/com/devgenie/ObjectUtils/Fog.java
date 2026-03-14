package com.devgenie.ObjectUtils;

import com.devgenie.core.Utils.MathObjects.Vector3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class Fog {

    public static final Fog NONE = new Fog(0, 1, Vector3.of(1));

    private static final float DEFAULT_DENSITY = 0.0035f;
    private static final float DEFAULT_GRADIENT = 5.0f;
    private static final Vector3fc DEFAULT_COLOUR = Vector3.ZERO;

    private float density;
    private float gradient;
    private Vector3f colour;

    public Fog(float density, float gradient, Vector3f colour) {
        this.density = density;
        this.gradient = gradient;
        this.colour = colour;
    }

    public Fog() {
        this.density = DEFAULT_DENSITY;
        this.gradient = DEFAULT_GRADIENT;
        this.colour = Vector3.of(DEFAULT_COLOUR);
    }

    public float getDensity() {
        return density;
    }

    public float getGradient() {
        return gradient;
    }

    public Vector3f getColour() {
        return colour;
    }

    public void setDensity(float density) {
        this.density = density;
    }

    public void setGradient(float gradient) {
        this.gradient = gradient;
    }

    public void setColour(Vector3f colour) {
        this.colour = colour;
    }
}
