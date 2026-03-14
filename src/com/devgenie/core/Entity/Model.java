package com.devgenie.core.Entity;

import com.devgenie.core.ObjectLoader;
import com.devgenie.texture.Texture;

public class Model {

    private int id;
    private int vertexCount;
    private Texture texture;

    // Private constructor to enforce factory usage (optional)
    private Model(int id, int vertexCount, Texture texture) {
        this.id = id;
        this.vertexCount = vertexCount;
        this.texture = texture;
    }

    // Original constructor for internal use only
    public Model(String modelFileName, String textureFileName, ObjectLoader loader) throws Exception {
        Model model = loader.loadOBJModel(modelFileName);
        this.id = model.getId();
        this.vertexCount = model.getVertexCount();
        this.setTexture(new Texture(ObjectLoader.loadTexture(textureFileName)));
    }

    public static Model of(String modelFileName, String textureFileName, ObjectLoader loader) throws Exception {
        Model model = loader.loadOBJModel(modelFileName);
        int id = model.getId();
        int vertexCount = model.getVertexCount();
        Texture texture = new Texture(ObjectLoader.loadTexture(textureFileName));
        return new Model(id, vertexCount, texture);
    }

    public static Model of(int id, int vertexCount) {
        return new Model(id, vertexCount, null);
    }

    public static Model of(int id, int vertexCount, Texture texture) {
        return new Model(id, vertexCount, texture);
    }

    public static Model of(Model model, Texture texture) {
        return new Model(model.getId(), model.getVertexCount(), texture);
    }

    public Texture getTexture() {
        return texture;
    }

    public void setTexture(Texture texture) {
        this.texture = texture;
    }

    public int getId() {
        return id;
    }

    public int getVertexCount() {
        return vertexCount;
    }
}
