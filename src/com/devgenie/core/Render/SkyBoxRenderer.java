package com.devgenie.core.Render;

import com.devgenie.core.Skybox.Skybox;
import com.devgenie.core.Camera;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Shader.SkyboxEntityShader;
import com.devgenie.core.Utils.MathObjects.Vector3;
import com.devgenie.core.WindowManager;
import com.devgenie.tests.Launcher;
import com.devgenie.texture.Texture;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class SkyBoxRenderer extends Renderer3D<Skybox> {
    private Skybox skybox;
    public static SkyBoxRenderer instance;

    private float time = 0;

    public SkyBoxRenderer(ObjectLoader loader) throws Exception {
        window = Launcher.getWindow();
        skybox = new Skybox(loader);
        this.shader = new SkyboxEntityShader();
        shader.GetUniformLocations();
    }

    public static SkyBoxRenderer create(ObjectLoader loader) throws Exception {
        return new SkyBoxRenderer(loader);
    }

    public static SkyBoxRenderer init(ObjectLoader loader) throws Exception {
        return instance == null ? instance = create(loader) : instance;
    }

    public static SkyBoxRenderer getInstance() {
        return instance;
    }

    private void textureUploading() {
        time += WindowManager.getFrameTimeSeconds() * 1000;
        time %= 24000;

        Texture night = skybox.getNight();
        Texture day = skybox.getDay();
        int texture1;
        int texture2;
        float blendFactor;
        if(time >= 0 && time < 5000){
            texture1 = night.getId();
            texture2 = night.getId();
            blendFactor = (time - 0)/(5000 - 0);
        }else if(time >= 5000 && time < 8000){
            texture1 = night.getId();
            texture2 = day.getId();
            blendFactor = (time - 5000)/(8000 - 5000);
        }else if(time >= 8000 && time < 21000){
            texture1 = day.getId();
            texture2 = day.getId();
            blendFactor = (time - 8000)/(21000 - 8000);
        }else{
            texture1 = day.getId();
            texture2 = night.getId();
            blendFactor = (time - 21000)/(24000 - 21000);
        }

        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL13.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP, texture1);
        GL13.glActiveTexture(GL13.GL_TEXTURE1);
        GL13.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP, texture2);
        shader.loadBlendFactor(blendFactor);

    }

    public void render(Camera camera) {
        shader.bind();
        textureUploading();
        shader.setUniformsBeforeRender(camera, window);
        GL30.glBindVertexArray(skybox.getCube().getId());
        GL20.glEnableVertexAttribArray(0);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, skybox.getCube().getVertexCount());
        GL20.glDisableVertexAttribArray(0);
        GL30.glBindVertexArray(0);
        shader.unbind();
    }
}
