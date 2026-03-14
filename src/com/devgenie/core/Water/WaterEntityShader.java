package com.devgenie.core.Water;

import com.devgenie.ObjectUtils.Fog;
import com.devgenie.core.Camera;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Shader.EntityShader;
import com.devgenie.core.Shader.ShaderProgram;
import com.devgenie.core.Utils.Maths;
import com.devgenie.core.WindowManager;
import org.joml.Matrix4f;


public class WaterEntityShader extends ShaderProgram<WaterTile> {

	private final static String VERTEX_FILE = "/shaders/waterVertex.glsl";
	private final static String FRAGMENT_FILE = "/shaders/waterFragment.glsl";

	public WaterEntityShader() throws Exception {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	public void GetUniformLocations() throws Exception {
		createUniform("projectionMatrix");
		createUniform("viewMatrix");
		createUniform("transformationMatrix");
		createUniform("reflectionTexture");
		createUniform("refractionTexture");
		createUniform("dudvMap");
		createUniform("moveFactor");
		createUniform("cameraPosition");
		createUniform("lightPosition");
		createUniform("lightColor");
		createUniform("normalMap");
		createUniform("gradient");
		createUniform("density");
	}

	public void SetUniformsBeforeRender(Camera camera, WindowManager window, Fog fog)
	{
		setUniform("reflectionTexture", 0);
		setUniform("refractionTexture", 1);
		setUniform("dudvMap", 2);
		setUniform("normalMap", 3);
		setUniform("viewMatrix", Maths.getViewMatrix(camera));
		setUniform("projectionMatrix", window.getProjectMatrix());
		setUniform("cameraPosition", camera.getPosition());
		setUniform("gradient", fog.getGradient());
		setUniform("density", fog.getDensity());
	}

	public void setTransformationMatrix(Matrix4f transformationMatrix) {
		setUniform("transformationMatrix", transformationMatrix);
	}

	public void setLight(Light sun) {
		setUniform("lightPosition", sun.getPosition());
		setUniform("lightColor", sun.getColor());
	}

	public void setMoveFactor(float moveFactor)
	{
		setUniform("moveFactor", moveFactor);
	}
}
