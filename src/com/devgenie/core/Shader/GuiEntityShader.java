package com.devgenie.core.Shader;

import com.devgenie.core.Utils.Maths;
import com.devgenie.core.guis.Gui;

public class GuiEntityShader extends ShaderProgram<Gui> {
    private static final String VERTEX_FILE = "/shaders/guiVertexShader.glsl";
    private static final String FRAGMENT_FILE = "/shaders/guiFragmentShader.glsl";


    public GuiEntityShader() throws Exception {
        super(VERTEX_FILE, FRAGMENT_FILE);
    }

    @Override
    public void GetUniformLocations() throws Exception
    {
        createUniform("transformationMatrix");
    }

    @Override
    public void setUniformsBeforeRender(Gui texture)
    {
        setUniform("transformationMatrix", Maths.createTransformationMatrix(texture.getPosition(), texture.getScale()));
    }
}
