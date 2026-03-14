package com.devgenie.core.Render;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.core.Camera;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Shader.EntityShader;
import com.devgenie.core.Shader.TerrainEntityShader;
import com.devgenie.core.WindowManager;
import com.devgenie.core.Terrains.Terrain;
import com.devgenie.tests.Launcher;
import com.devgenie.texture.TerrainTexturePack;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.util.List;

public class TerrainRenderer extends Renderer3D<Terrain> {
    private static final WindowManager window = Launcher.getWindow();
    public static TerrainRenderer instance;

    public TerrainRenderer() throws Exception {
        this.shader = new TerrainEntityShader();
        this.shader.GetUniformLocations();
    }

    public static TerrainRenderer create() throws Exception {
        return new TerrainRenderer();
    }

    public static TerrainRenderer init() throws Exception {
        return instance == null ? instance = create() : instance;
    }

    public static TerrainRenderer getInstance() {
        return instance;
    }

    public void render(Camera camera) {
        shader.bind();
        shader.setUniformsBeforeRender(camera, lights, window, true, clipPlane, fog);
        for (Terrain terrain: renderList) {
            prepareTerrain(terrain);
            shader.prepareInstance(terrain);
            GL11.glDrawElements(GL11.GL_TRIANGLES, terrain.getModel().getVertexCount(), GL11.GL_UNSIGNED_INT, 0);
            unbindTerrain();
        }
        shader.unbind();
    }

    private void prepareTerrain(Terrain terrain) {
        GL30.glBindVertexArray(terrain.getModel().getId());
        GL20.glEnableVertexAttribArray(0);
        GL20.glEnableVertexAttribArray(1);
        GL20.glEnableVertexAttribArray(2);
        bindTextures(terrain);
        shader.connectTextureUnits();
    }

    private void bindTextures(Terrain terrain)
    {
        TerrainTexturePack texturePack = terrain.getTexturePack();
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texturePack.getBackgroundTexture().getTextureID());
        GL13.glActiveTexture(GL13.GL_TEXTURE1);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texturePack.getrTexture().getTextureID());
        GL13.glActiveTexture(GL13.GL_TEXTURE2);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texturePack.getgTexture().getTextureID());
        GL13.glActiveTexture(GL13.GL_TEXTURE3);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texturePack.getbTexture().getTextureID());
        GL13.glActiveTexture(GL13.GL_TEXTURE4);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, terrain.getBlendMap().getTextureID());
    }

    private void unbindTerrain() {
        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL20.glDisableVertexAttribArray(2);
        GL30.glBindVertexArray(0);
    }
}
