package com.devgenie.core.Particle;

public class ParticleTexture {

    private int textureId;
    private int numberOfRows;

    // Constructor
    public ParticleTexture(int textureId, int numberOfRows) {
        this.textureId = textureId;
        this.numberOfRows = numberOfRows;
    }

    // Factory method
    public static ParticleTexture of(int textureId, int numberOfRows) {
        return new ParticleTexture(textureId, numberOfRows);
    }

    public int getTextureId() {
        return textureId;
    }

    public int getNumberOfRows() {
        return numberOfRows;
    }
}
