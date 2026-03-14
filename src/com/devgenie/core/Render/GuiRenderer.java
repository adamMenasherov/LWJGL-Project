package com.devgenie.core.Render;

import com.devgenie.core.Entity.Model;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Shader.GuiEntityShader;
import com.devgenie.core.guis.Gui;
import org.lwjgl.opengl.*;

public class GuiRenderer extends Renderer2D<Gui> {

    private final Model quad;
    public static GuiRenderer instance;

    public GuiRenderer(ObjectLoader loader) throws Exception
    {
        this.shader = new GuiEntityShader();
        float[] positions = {-1, 1, -1, -1, 1, 1, 1, -1};
        quad = loader.loadModel(positions, 2);
        this.shader.GetUniformLocations();
    }

    public static GuiRenderer create(ObjectLoader loader) throws Exception {
        return new GuiRenderer(loader);
    }

    public static GuiRenderer init(ObjectLoader loader) throws Exception {
        return instance == null ? instance = create(loader) : instance;
    }

    public static GuiRenderer getInstance() {
        return instance;
    }


    public void render()
    {
        shader.bind();
        GL30.glBindVertexArray(quad.getId());
        GL20.glEnableVertexAttribArray(0);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        for (Gui gui: renderList)
        {
            shader.setUniformsBeforeRender(gui);
            GL13.glActiveTexture(GL14.GL_TEXTURE0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, gui.getTexture());
            GL11.glDrawArrays(GL11.GL_TRIANGLE_STRIP, 0, quad.getVertexCount());
        }

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL20.glDisableVertexAttribArray(0);
        GL30.glBindVertexArray(0);
        shader.unbind();
    }
}
