package com.devgenie.core.Render;

import com.devgenie.core.Camera;
import com.devgenie.core.Entity.Model;

import com.devgenie.core.Lighting.Light;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Utils.Maths;
import com.devgenie.core.Water.WaterEntityShader;
import com.devgenie.core.Water.WaterFrameBuffers;
import com.devgenie.core.Water.WaterTile;
import com.devgenie.core.WindowManager;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class WaterRenderer extends Renderer3D<WaterTile> {

	private final String DUDV_STRING_FILE = "Textures/waterDUDV.png";
	private final String NORMAL_MAP_STRING_FILE = "Textures/normal.png";

	public static WaterRenderer instance;

	private WaterFrameBuffers FBO;
	private Model quad;
	private WaterEntityShader shader;

	private static final float WAVE_SPEED = 0.08F;
	private float moveFactor = 0;


	public static WaterRenderer create(ObjectLoader loader, WaterFrameBuffers fbo) throws Exception {
		return new WaterRenderer(loader, fbo);
	}

	public static WaterRenderer init(ObjectLoader loader, WaterFrameBuffers fbo) throws Exception {
		return instance == null ? instance = create(loader, fbo) : instance;
	}

	public static WaterRenderer getInstance() {
		return instance;
	}

	public WaterRenderer(ObjectLoader loader, WaterFrameBuffers FBO) throws Exception {
		this.shader = new WaterEntityShader();
		this.FBO = FBO;
		setUpVAO(loader);
	}

	@Override
	public void render(Camera camera) throws Exception {
		shader.bind();
		prepareRender(camera, window, sun);
		for (WaterTile tile : renderList) {
			Matrix4f modelMatrix = Maths.createTransformationMatrix(
					new Vector3f(tile.getX(), tile.getHeight(), tile.getZ()), new Vector3f(0, 0, 0),
					WaterTile.TILE_SIZE);
			shader.setTransformationMatrix(modelMatrix);
			GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, quad.getVertexCount());
		}
		unbind();
	}
	
	private void prepareRender(Camera camera, WindowManager window, Light sun) throws Exception {
		shader.GetUniformLocations();
		shader.SetUniformsBeforeRender(camera, window, fog);
		moveFactor += WAVE_SPEED * WindowManager.getFrameTimeSeconds();
		moveFactor %= 1;
		shader.setMoveFactor(moveFactor);
		shader.setLight(sun);
		GL30.glBindVertexArray(quad.getId());
		GL20.glEnableVertexAttribArray(0);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, FBO.getReflectionTexture());
		GL13.glActiveTexture(GL13.GL_TEXTURE1);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, FBO.getRefractionTexture());
		GL13.glActiveTexture(GL13.GL_TEXTURE2);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, ObjectLoader.loadTexture(DUDV_STRING_FILE));
		GL13.glActiveTexture(GL13.GL_TEXTURE3);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, ObjectLoader.loadTexture(NORMAL_MAP_STRING_FILE));
	}
	
	private void unbind(){
		GL20.glDisableVertexAttribArray(0);
		GL30.glBindVertexArray(0);
		shader.unbind();
	}

	private void setUpVAO(ObjectLoader loader) throws Exception {
		// Just x and z vertex positions here, y is set to 0 in v.shader
		float[] vertices = { -1, -1, -1, 1, 1, -1, 1, -1, -1, 1, 1, 1 };
		quad = loader.loadModel(vertices, 2);
	}

}
