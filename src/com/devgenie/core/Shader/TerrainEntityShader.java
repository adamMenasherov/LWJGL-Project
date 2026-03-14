package com.devgenie.core.Shader;

import com.devgenie.core.Terrains.Terrain;
import com.devgenie.core.Utils.Maths;

public class TerrainEntityShader extends ShaderProgram<Terrain> {
    private static final String VERTEX_FILE = "/shaders/terrainVertexShader.glsl";
    private static final String FRAGMENT_FILE = "/shaders/terrainFragmentShader.glsl";

    public TerrainEntityShader() throws Exception {
        super(VERTEX_FILE, FRAGMENT_FILE);
    }

    @Override
    public void GetUniformLocations() throws Exception
    {
        createUniform("transformationMatrix");
        createUniform("projectionMatrix");
        createUniform("viewMatrix");
        createUniform("shineDamper");
        createUniform("reflectivity");
        createUniform("fogColor");
        createUniform("plane");
        createUniform("gradient");
        createUniform("density");
        createTextureUniforms();
        for (int i = 0; i < MAX_LIGHTS; i++)
        {
            lightPosition[i] = createUniformReturnID(String.format("%s[%d]", LIGHT_POS, i));
            lightColor[i] = createUniformReturnID(String.format("%s[%d]", LIGHT_COL, i));
            attenuation[i] = createUniformReturnID(String.format("%s[%d]", ATTENUATION, i));
        }
    }

    @Override
    public void connectTextureUnits() {
        setUniform("backgroundTexture", 0);
        setUniform("rTexture", 1);
        setUniform("gTexture", 2);
        setUniform("bTexture", 3);
        setUniform("blendMap", 4);
    }

    @Override
    public void prepareInstance(Terrain terrain){
        setUniform("transformationMatrix", Maths.createTransformationMatrix(terrain));
        setUniform("shineDamper",1);
        setUniform("reflectivity", 0);
    }
    private void createTextureUniforms() throws Exception {
        createUniform("backgroundTexture");
        createUniform("rTexture");
        createUniform("gTexture");
        createUniform("bTexture");
        createUniform("blendMap");
    }
}
