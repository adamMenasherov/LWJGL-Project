package com.devgenie.core.Shader;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.ObjectUtils.Fog;
import com.devgenie.core.Camera;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Terrains.Terrain;
import com.devgenie.core.Utils.Maths;
import com.devgenie.core.Utils.Utils;
import com.devgenie.core.WindowManager;
import com.devgenie.core.guis.Gui;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class ShaderProgram<T> {
    protected static final int MAX_LIGHTS = 4; // Max amount of direction lights possible
    public static final String LIGHT_POS = "lightPosition", LIGHT_COL = "lightColor", ATTENUATION = "attenuation";

    protected final int programId; // The shader program
    protected List<Integer> shaderModules = new ArrayList<>(); // The shader modules (their id numbers)
    protected final Map<String, Integer> uniforms = new HashMap<>(); // A mapping from uniform name to its id

    // Int arrays of the directional light positions, colors and attenuations.
    protected int[] lightPosition = new int[MAX_LIGHTS];
    protected int[] lightColor = new int[MAX_LIGHTS];
    protected int[] attenuation = new int[MAX_LIGHTS];


    public ShaderProgram(String vertexFilePath, String fragmentFilePath) throws Exception {
        programId = GL20.glCreateProgram(); // Creating the shader program
        if (programId == 0)
            throw new Exception("Could not create shader");

        // List of ShaderModuleData that includes the vertex/fragment shaders info
        List<EntityShader.ShaderModuleData> shaderModuleDataList = new ArrayList<>();
        // Adding the info for both the shaders we use
        shaderModuleDataList.add(new EntityShader.ShaderModuleData(Utils.loadResource(vertexFilePath), GL20.GL_VERTEX_SHADER));
        shaderModuleDataList.add(new EntityShader.ShaderModuleData(Utils.loadResource(fragmentFilePath), GL20.GL_FRAGMENT_SHADER));

        shaderModuleDataList.forEach(s -> {
            try {
                shaderModules.add(createShader(s.shaderFile, s.shaderType)); // Adding the ID of the final shader
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        link(); // Linking the program
    }


    /**
     * Retrieves the uniform ID (without putting it in the uniform hashmap)
     * @param uniformName the name of the uniform in the shader files
     * @return the ID of the uniform
     * @throws Exception uniform wasn't found
     */
    public int createUniformReturnID(String uniformName) throws Exception
    {
        int uniformLoaction = GL20.glGetUniformLocation(programId, uniformName); // Getting the uniform ID with the uniform name
        if (uniformLoaction < 0) // Uniform wasn't found
            throw new Exception(String.format("Couldn't find uniform: %s", uniformName));

        return uniformLoaction;
    }


    /**
     * Retrieves the uniform ID and putting it in the uniform hashmap
     * @param uniformName the name of the uniform
     * @throws Exception uniform wasn't found
     */
    public void createUniform(String uniformName) throws Exception
    {
        int uniformLoaction = GL20.glGetUniformLocation(programId, uniformName); // Getting the uniform ID with the uniform name
        if (uniformLoaction < 0) // Uniform wasn't found
            throw new Exception(String.format("Couldn't find uniform: %s", uniformName));

        uniforms.put(uniformName, uniformLoaction); // Creating an entry in the hashmap of the id correlated with the name
    }

    /**
     * Creating a shader and attaching it to the program.
     * @param shaderCode the contents of the shader file
     * @param shaderType the shader type (vertex/fragment)
     * @return returns the shader ID
     * @throws Exception
     */
    private int createShader(String shaderCode, int shaderType) throws Exception {
        // Creating shader with certain type (fragment, vertex)
        int shaderID = GL20.glCreateShader(shaderType);
        if (shaderID == 0) { // Shader creation failed
            throw new Exception(String.format("Error creating shader. Type: %d", shaderType));
        }

        // Linking with source code and compiling
        GL20.glShaderSource(shaderID, shaderCode);
        GL20.glCompileShader(shaderID);

        if (GL20.glGetShaderi(shaderID, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) { // Checking compilation
            throw new Exception(String.format("Could not compile shader: %d, info: %s", shaderType, GL20.glGetShaderInfoLog(shaderID, 1024)));
        }

        // Attaching shader to program
        GL20.glAttachShader(programId, shaderID);

        return shaderID;
    }


    /**
     * Linking the program (checking the in's/out's and uniforms are valid) and validating it.
     * @throws Exception the linking/validation process failed
     */
    public void link() throws Exception {
        // Linking program
        GL20.glLinkProgram(programId);
        if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) // Checking linking
        {
            throw new Exception(String.format("Could not link program, info: %s", GL20.glGetProgramInfoLog(programId)));
        }

        // Detaching and deleting shaders after the linking has been made
        shaderModules.forEach(s -> GL20.glDetachShader(programId, s));
        shaderModules.forEach(GL30::glDeleteShader);

        // Validating for extra-safety
        GL20.glValidateProgram(programId);
        if (GL20.glGetProgrami(programId, GL20.GL_VALIDATE_STATUS) == GL11.GL_FALSE)
        {
            throw new Exception(String.format("Unable to validate shader code: %s", GL20.glGetProgramInfoLog(programId, 1024)));
        }
    }


    /**
     * Setting a Matrix4f uniform in the shader
     * @param uniformName the name of the uniform
     * @param value
     */
    public void setUniform(String uniformName, Matrix4f value) {
        try (MemoryStack stack = MemoryStack.stackPush())
        {
            GL20.glUniformMatrix4fv(uniforms.get(uniformName), false, value.get(stack.mallocFloat(16)));
        }
    }

    public void setUniformLight(List<Light> lights) {
        for (int i = 0; i < MAX_LIGHTS; i++)
        {
            if (i < lights.size()) {
                GL20.glUniform3f(lightPosition[i], lights.get(i).getPosition().x, lights.get(i).getPosition().y, lights.get(i).getPosition().z);
                GL20.glUniform3f(lightColor[i], lights.get(i).getColor().x, lights.get(i).getColor().y, lights.get(i).getColor().z);
                GL20.glUniform3f(attenuation[i], lights.get(i).getAttenuation().x, lights.get(i).getAttenuation().y, lights.get(i).getAttenuation().z);
            }
            else
            {
                GL20.glUniform3f(lightPosition[i], 0, 0, 0);
                GL20.glUniform3f(lightColor[i], 0, 0, 0);
                GL20.glUniform3f(attenuation[i], 1, 0, 0);
            }
        }
    }


    public void setUniform(String uniformName, int value)
    {
        GL20.glUniform1i(uniforms.get(uniformName), value);
    }

    public void setUniform(String uniformName, Vector3f value) {
        GL20.glUniform3f(uniforms.get(uniformName), value.x, value.y, value.z);
    }

    public void setUniform(String uniformName, Vector2f value) {
        GL20.glUniform2f(uniforms.get(uniformName), value.x, value.y);
    }

    public void setUniform(String uniformName, Vector4f value) {
        GL20.glUniform4f(uniforms.get(uniformName), value.x, value.y, value.z, value.w);
    }

    public void setUniform(String uniformName, ClipPlane plane) {
        Vector4f planeVector = plane.getValue();
        GL20.glUniform4f(uniforms.get(uniformName), planeVector.x, planeVector.y, planeVector.z, planeVector.w);
    }

    public void setUniform(String uniformName, boolean value) {
        int res = 0;
        if (value)
            res = 1;
        GL20.glUniform1i(uniforms.get(uniformName), res);
    }

    public void setUniform(String uniformName, float value) {
        GL20.glUniform1f(uniforms.get(uniformName), value);
    }


    public void unbind() {
        GL20.glUseProgram(0);
    }

    public void bind() {
        GL20.glUseProgram(programId);
    }

    public void cleanup()
    {
        unbind();
        if (programId != 0) {
            GL20.glDeleteProgram(programId);
        }
    }

    public abstract void GetUniformLocations() throws Exception;


    /**
     * A class of ShaderModuleData
     * @param shaderFile The path of the shader File
     * @param shaderType The type of shader (vertex, fragment)
     */
    public record ShaderModuleData(String shaderFile, int shaderType) {}

    public void setUniformsBeforeRender(Camera camera, List<Light> lights, WindowManager window, boolean isTerrain, ClipPlane clipPlane, Fog fog) {
        if (!isTerrain)
        {
            setUniform("textureSampler", 0);
        }
        setUniform("projectionMatrix", window.getProjectMatrix());
        setUniform("viewMatrix", Maths.getViewMatrix(camera));
        setUniformLight(lights);
        setUniform("fogColor", fog.getColour());
        setUniform("plane", clipPlane);
        setUniform("density", fog.getDensity());
        setUniform("gradient", fog.getGradient());
    }

    public void setUniformsBeforeRender(Camera camera, WindowManager window) {}

    public void loadFogColor(float r, float g, float b) {}

    public void loadBlendFactor(float blendFactor) {}

    public void connectTextureUnits() {}

    public void prepareInstance(Terrain terrain) {}

    public void setUniformsBeforeRender(Matrix4f modelViewMatrix, WindowManager window) {}
    public void setUniformsBeforeRender(Gui texture) {}
}
