package com.devgenie.texture;

import com.devgenie.core.ObjectLoader;

public class TerrainTexturePack {

    private TerrainTexture backgroundTexture;
    private TerrainTexture rTexture;
    private TerrainTexture gTexture;
    private TerrainTexture bTexture;

    public static Builder of() {
        return new Builder();
    }

    // Private constructor
    private TerrainTexturePack() {}

    // Getters
    public TerrainTexture getBackgroundTexture() {
        return backgroundTexture;
    }

    public TerrainTexture getrTexture() {
        return rTexture;
    }

    public TerrainTexture getgTexture() {
        return gTexture;
    }

    public TerrainTexture getbTexture() {
        return bTexture;
    }

    // Static Builder class
    public static class Builder {
        private TerrainTexture backgroundTexture;
        private TerrainTexture rTexture;
        private TerrainTexture gTexture;
        private TerrainTexture bTexture;

        public Builder setBackgroundTexture(String background) throws Exception {
            this.backgroundTexture = new TerrainTexture(ObjectLoader.loadTexture(background));
            return this;
        }

        public Builder setRTexture(String r) throws Exception {
            this.rTexture = new TerrainTexture(ObjectLoader.loadTexture(r));
            return this;
        }


        public Builder setGTexture(String g) throws Exception {
            this.gTexture = new TerrainTexture(ObjectLoader.loadTexture(g));
            return this;
        }


        public Builder setBTexture(String b) throws Exception {
            this.bTexture = new TerrainTexture(ObjectLoader.loadTexture(b));
            return this;
        }

        public TerrainTexturePack create() {
            TerrainTexturePack pack = new TerrainTexturePack();
            pack.backgroundTexture = this.backgroundTexture;
            pack.rTexture = this.rTexture;
            pack.gTexture = this.gTexture;
            pack.bTexture = this.bTexture;
            return pack;
        }
    }
}
