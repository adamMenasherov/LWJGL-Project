package com.devgenie.core.Render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devgenie.core.Camera;
import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Entity.Model;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Particle.Particle;
import com.devgenie.core.Particle.ParticleMaster;
import com.devgenie.core.Particle.ParticleTexture;
import com.devgenie.core.Shader.EntityShader;
import com.devgenie.core.Shader.ParticleShader;
import com.devgenie.core.Utils.Maths;
import com.devgenie.core.WindowManager;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;


public class ParticleRenderer extends Renderer3D<Particle> {
	
	private static final float[] VERTICES = {-0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, -0.5f};
	public static ParticleRenderer instance;
	private Model quad;
	
	public ParticleRenderer(ObjectLoader loader) throws Exception {
		quad = loader.loadModel(VERTICES, 2);
		this.shader = new ParticleShader();
		shader.bind();
		shader.GetUniformLocations();
		shader.unbind();
	}

	public static ParticleRenderer create(ObjectLoader loader) throws Exception {
		return new ParticleRenderer(loader);
	}

	public static ParticleRenderer init(ObjectLoader loader) throws Exception {
		return instance == null ? instance = create(loader) : instance;
	}

	public static ParticleRenderer getInstance() {
		return instance;
	}

	@Override
	public void render(Camera camera) {
		prepare();
		Map<ParticleTexture, List<Particle>> particles = ParticleMaster.getParticles();
		Matrix4f viewMatrix = Maths.getViewMatrix(camera);
		for (ParticleTexture texture : particles.keySet()) {
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.getTextureId());
			for (Particle particle : particles.get(texture)){
				updateModelViewMatrix(window, particle.getPosition(), particle.getRotation(), particle.getScale(), viewMatrix);
				GL11.glDrawArrays(GL11.GL_TRIANGLE_STRIP, 0, quad.getVertexCount());
			}
		}
		finishRendering();
	}
	private void updateModelViewMatrix(WindowManager window,
									   Vector3f position,
									   float rotation,
									   float scale,
									   Matrix4f viewMatrix)
	{
		// build your world-space billboard matrix:
		Matrix4f worldMatrix = new Matrix4f()
				.translate(position)
				// your rotation/scale goes here, or after set3x3 if you want to keep it
				.rotateZ(rotation)
				.scale(scale)
				.set3x3(new Matrix3f(viewMatrix).transpose());

		// HOST your product into a brand-new matrix so viewMatrix stays pristine:
		Matrix4f modelViewMatrix = new Matrix4f();
		viewMatrix.mul(worldMatrix, modelViewMatrix);

		shader.setUniformsBeforeRender(modelViewMatrix, window);
	}

	public void prepare(){
		shader.bind();
		GL30.glBindVertexArray(quad.getId());
		GL20.glEnableVertexAttribArray(0);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glDepthMask(false);
	}
	
	private void finishRendering(){
		GL11.glDepthMask(true);
		GL11.glDisable(GL11.GL_BLEND);
		GL20.glDisableVertexAttribArray(0);
		GL30.glBindVertexArray(0);
		shader.unbind();
	}
}
