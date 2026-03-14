package com.devgenie.core.Utils.MathObjects;

import org.joml.Vector3f;
import org.joml.Vector3fc;

public class Vector3 {
    public static Vector3f ZERO = Vector3.of(0);
    public static Vector3f ONE = Vector3.of(1);


    public static Vector3f of(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    public static Vector3f of(int i) {
        return new Vector3f(i, i, i);
    }
    public static Vector3f of(float i) {
        return new Vector3f(i, i, i);
    }

    public static Vector3f of(Vector3fc v) {
        return new Vector3f(v.x(), v.y(), v.z());
    }
}
