package com.devgenie.core.Skybox;

import com.devgenie.core.Entity.Model;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Render.SkyBoxRenderer;
import com.devgenie.texture.Texture;

public class Skybox {
    private static final float CUBE_SIZE = 500f;
    private static String[] DAY_TEXTURE_FILES = {"right", "left", "top", "bottom", "back", "front"};
    private static String[] NIGHT_TEXTURE_FILES = {"nightRight", "nightLeft", "nightTop", "nightBottom", "nightBack", "nightFront"};

    private String dayDir = "/CubeBox/DaySkyBox/";
    private String nightDir = "/CubeBox/NightSkyBox/";

    private static final float[] POSITIONS = {
            -1, -1, -1,
            1, -1, -1,
            1,  1, -1,
            -1,  1, -1,
            -1, -1,  1,
            1, -1,  1,
            1,  1,  1,
            -1,  1,  1
    };

    private static final int[] INDICES = {
            3, 0, 1, 1, 2, 3,
            4, 0, 3, 3, 7, 4,
            1, 5, 6, 6, 2, 1,
            4, 7, 6, 6, 5, 4,
            3, 2, 6, 6, 7, 3,
            0, 4, 1, 1, 4, 5
    };

    private Model cube;

    private Texture day, night;

    public Skybox(ObjectLoader loader) throws Exception  {
        this.cube = loader.loadModel(buildVertices(CUBE_SIZE), 3);
        this.day = new Texture(loader.loadCubeMap(DAY_TEXTURE_FILES, dayDir));
        this.night = new Texture(loader.loadCubeMap(NIGHT_TEXTURE_FILES, nightDir));
    }

    public Skybox(ObjectLoader loader, float size) throws Exception  {
        this.cube = loader.loadModel(buildVertices(size), 3);
        this.day = new Texture(loader.loadCubeMap(DAY_TEXTURE_FILES, dayDir));
        this.night = new Texture(loader.loadCubeMap(NIGHT_TEXTURE_FILES, nightDir));
    }

    private static float[] buildVertices(float size) {
        float[] vertices = new float[INDICES.length * 3];
        for (int i = 0; i < INDICES.length; i++) {
            int idx = INDICES[i] * 3;
            vertices[i * 3]     = POSITIONS[idx]     * size;
            vertices[i * 3 + 1] = POSITIONS[idx + 1] * size;
            vertices[i * 3 + 2] = POSITIONS[idx + 2] * size;
        }
        return vertices;
    }


    public Model getCube() {
        return cube;
    }

    public Texture getDay() {
        return day;
    }

    public Texture getNight() {
        return night;
    }


    public void process() {
        SkyBoxRenderer.getInstance().process(this);
    }
}
