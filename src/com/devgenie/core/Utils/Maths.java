package com.devgenie.core.Utils;

import com.devgenie.core.Camera;
import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Terrains.Terrain;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector2f;

public class Maths {
    public static Matrix4f createTransformationMatrix(Vector2f translation, Vector2f scale) {
        Matrix4f matrix = new Matrix4f().identity();
        matrix.translate(translation.x, translation.y, 0f);
        matrix.scale(scale.x, scale.y, 1f);
        return matrix;
    }

    public static Matrix4f createTransformationMatrix(Vector3f translation, Vector3f rotation ,float scale) {
        Matrix4f matrix = new Matrix4f().identity();
        matrix.translate(translation.x, translation.y, translation.z);
        matrix.rotateX((float) java.lang.Math.toRadians(rotation.x))
                .rotateY((float) java.lang.Math.toRadians(rotation.y))
                .rotateZ((float) java.lang.Math.toRadians(rotation.z)).
                scale(scale);

        return matrix;
    }

    public static Matrix4f createTransformationMatrix(Entity entity) {
        Matrix4f matrix = new Matrix4f();
        matrix.identity().translate(entity.getPos())
                .rotateX((float) java.lang.Math.toRadians(entity.getRotation().x))
                .rotateY((float) java.lang.Math.toRadians(entity.getRotation().y))
                .rotateZ((float) java.lang.Math.toRadians(entity.getRotation().z)).
                scale(entity.getScale());

        return matrix;
    }

    public static Matrix4f createTransformationMatrix(Terrain terrain) {
        Matrix4f matrix = new Matrix4f();
        matrix.identity().translate(new Vector3f(terrain.getX(), 0, terrain.getZ())).scale(1);

        return matrix;
    }

    public static Matrix4f getViewMatrix(Camera camera) {
        Vector3f pos = camera.getPosition();
        Vector3f rot = camera.getRotation();
        Matrix4f matrix = new Matrix4f().identity();

        matrix.rotate((float) java.lang.Math.toRadians(rot.x), new Vector3f(1, 0, 0))
                .rotate((float) java.lang.Math.toRadians(rot.y), new Vector3f(0, 1, 0))
                .rotate((float) java.lang.Math.toRadians(rot.z), new Vector3f(0, 0, 1));

        matrix.translate(-pos.x, -pos.y, -pos.z);
        return matrix;
    }

    public static float barryCentric(Vector3f p1, Vector3f p2, Vector3f p3, Vector2f pos) {
        float det = (p2.z - p3.z) * (p1.x - p3.x) + (p3.x - p2.x) * (p1.z - p3.z);
        float l1 = ((p2.z - p3.z) * (pos.x - p3.x) + (p3.x - p2.x) * (pos.y - p3.z)) / det;
        float l2 = ((p3.z - p1.z) * (pos.x - p3.x) + (p1.x - p3.x) * (pos.y - p3.z)) / det;
        float l3 = 1.0f - l1 - l2;
        return l1 * p1.y + l2 * p2.y + l3 * p3.y;
    }

    public static Matrix4f createTransformationMatrix(Vector3f pos, float x, float y, float z, float scale)
    {
        Matrix4f matrix = new Matrix4f();
        matrix.identity().translate(pos)
                .rotateX((float) java.lang.Math.toRadians(x))
                .rotateY((float) java.lang.Math.toRadians(y))
                .rotateZ((float) java.lang.Math.toRadians(z)).
                scale(scale);

        return matrix;
    }
}
