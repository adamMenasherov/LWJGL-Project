package com.devgenie.texture;

import com.devgenie.core.ObjectLoader;

public class TerrainTexture {
    private int textureID;

    public static TerrainTexture of(String textureName) throws Exception {
        return new TerrainTexture(ObjectLoader.loadTexture(textureName));
    }


    public TerrainTexture(int textureID)
    {
        this.textureID = textureID;
    }

    public int getTextureID() {
        return textureID;
    }
}
