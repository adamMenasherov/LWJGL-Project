package com.devgenie.core.Entity;

import com.devgenie.core.Render.EntityRenderer;
import org.joml.Vector3f;

public class Entity {

    private Model model;
    private Vector3f pos, rotation = new Vector3f(0, 0, 0);
    private float scale;
    private int textureIndex = 0;

    // Constructor 1
    public Entity(Model model, Vector3f pos, Vector3f rotation, float scale) {
        this.model = model;
        this.pos = pos;
        this.rotation = rotation;
        this.scale = scale;
    }

    // Constructor 2 (with texture index)
    public Entity(Model model, int index, Vector3f position, Vector3f rotation, float scale) {
        this.textureIndex = index;
        this.model = model;
        this.pos = position;
        this.rotation = rotation;
        this.scale = scale;
    }

    // Factory method for constructor without texture index
    public static Entity of(Model model, Vector3f pos, Vector3f rotation, float scale) {
        return new Entity(model, pos, rotation, scale);
    }

    // Factory method for constructor with texture index
    public static Entity of(Model model, int index, Vector3f position, Vector3f rotation, float scale) {
        return new Entity(model, index, position, rotation, scale);
    }

    public void incPos(float x, float y, float z) {
        this.pos.x += x;
        this.pos.y += y;
        this.pos.z += z;
    }

    public void setPos(float x, float y, float z) {
        this.pos.x = x;
        this.pos.y = y;
        this.pos.z = z;
    }

    public void incRotation(float x, float y, float z) {
        this.rotation.x += x;
        this.rotation.y += y;
        this.rotation.z += z;
    }

    public void setRotation(float x, float y, float z) {
        this.rotation.x = x;
        this.rotation.y = y;
        this.rotation.z = z;
    }

    public Model getModel() {
        return model;
    }

    public Vector3f getPos() {
        return pos;
    }

    public Vector3f getRotation() {
        return rotation;
    }

    public float getScale() {
        return scale;
    }

    public float getTextureXOffset() {
        int column = textureIndex % model.getTexture().getNumberOfRows();
        return (float) column / (float) model.getTexture().getNumberOfRows();
    }

    public float getTextureYOffset() {
        int row = textureIndex / model.getTexture().getNumberOfRows();
        return (float) row / (float) model.getTexture().getNumberOfRows();
    }

    public void process() {
        EntityRenderer.getInstance().process(this);
    }
}
