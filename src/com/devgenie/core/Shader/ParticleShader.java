package com.devgenie.core.Shader;

import com.devgenie.core.Particle.Particle;
import com.devgenie.core.WindowManager;
import org.joml.Matrix4f;

public class ParticleShader extends ShaderProgram<Particle> {

	private static final String VERTEX_FILE = "/shaders/particleVShader.glsl";
	private static final String FRAGMENT_FILE = "/shaders/particleFShader.glsl";

	public ParticleShader() throws Exception {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	public void GetUniformLocations() throws Exception {
		createUniform("modelViewMatrix");
		createUniform("projectionMatrix");
		createUniform("particleTexture");
	}

	@Override
	public void setUniformsBeforeRender(Matrix4f modelViewMatrix, WindowManager window) {
		setUniform("particleTexture", 0);
		setUniform("modelViewMatrix", modelViewMatrix);
		setUniform("projectionMatrix", window.getProjectMatrix());
	}
}
