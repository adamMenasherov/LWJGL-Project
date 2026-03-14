package com.devgenie.core.Shader;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.core.Camera;
import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Utils.Maths;
import com.devgenie.core.Utils.Utils;
import com.devgenie.core.WindowManager;
import org.joml.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityShader extends ShaderProgram<Entity>{
    // Names of the general vertex/shader files
    private static final String VERTEX_FILE = "/shaders/vertex.glsl";
    private static final String FRAGMENT_FILE = "/shaders/fragment.glsl";


    public EntityShader() throws Exception
    {
        super(VERTEX_FILE, FRAGMENT_FILE); // Constructing a program with the vertex/fragment files from above
    }

    public void GetUniformLocations() throws Exception {
        createUniform("textureSampler");
        createUniform("transformationMatrix");
        createUniform("projectionMatrix");
        createUniform("viewMatrix");
        createUniform("shineDamper");
        createUniform("reflectivity");
        createUniform("useFakeLighting");
        createUniform("fogColor");
        createUniform("plane");
        createUniform("gradient");
        createUniform("density");
        for (int i = 0; i < MAX_LIGHTS; i++)
        {
            // Filling position/color arrays with the uniform locations of the arrays in shader code
            lightPosition[i] = createUniformReturnID(String.format("%s[%d]", LIGHT_POS, i));
            lightColor[i] = createUniformReturnID(String.format("%s[%d]", LIGHT_COL, i));
            attenuation[i] = createUniformReturnID(String.format("%s[%d]", ATTENUATION, i));
        }
    }
}

