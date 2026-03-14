package com.devgenie.core.Shader;

import com.devgenie.core.Skybox.Skybox;
import com.devgenie.core.Camera;
import com.devgenie.core.Utils.Maths;
import com.devgenie.core.WindowManager;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SkyboxEntityShader extends ShaderProgram<Skybox> {
    private static final String VERTEX_FILE = "/shaders/skyboxVertexShader.glsl";
    private static final String FRAGMENT_FILE = "/shaders/skyboxFragmentShader.glsl";

    private static final float ROTATE_SPEED = 1F;
    private static float rotation = 0;

    public SkyboxEntityShader() throws Exception {
        super(VERTEX_FILE, FRAGMENT_FILE);
    }

    @Override
    public void GetUniformLocations() throws Exception {
        createUniform("projectionMatrix");
        createUniform("viewMatrix");
        createUniform("fogColor");
        createUniform("cubeMap");
        createUniform("cubeMap2");
        createUniform("blendFactor");
        createUniform("useFogUniform");
    }


    @Override
    public void setUniformsBeforeRender(Camera camera, WindowManager window) {
        setUniform("projectionMatrix", window.getProjectMatrix());
        setUniform("viewMatrix",getViewMatrixSkyBox(camera));
        setUniform("cubeMap", 0);
        setUniform("cubeMap2", 1);
        setUniform("useFogUniform", 0);
    }

    @Override
    public void loadFogColor(float r, float g, float b) {
        setUniform("fogColor", new Vector3f(r, g, b));
        setUniform("useFogUniform", 1);
    }

    @Override
    public void loadBlendFactor(float blendFactor) {
        setUniform("blendFactor", blendFactor);
    }


    private static Matrix4f getViewMatrixSkyBox(Camera camera) {
        Matrix4f matrix = Maths.getViewMatrix(camera);
        matrix.m30(0);
        matrix.m31(0);
        matrix.m32(0);

        rotation += ROTATE_SPEED * WindowManager.getFrameTimeSeconds();
        matrix.rotate((float)Math.toRadians(rotation), new Vector3f(0, 1, 0), matrix);

        return matrix;
    }
}
