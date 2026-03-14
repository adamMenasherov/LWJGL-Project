package com.devgenie.core.Water;

import com.devgenie.core.WindowManager;
import org.lwjgl.BufferUtils;

import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL32.*;

public class WaterFrameBuffers {

	private WindowManager window;
	// FBO dimensions
	public static final int REFLECTION_WIDTH = 1920;
	public static final int REFLECTION_HEIGHT = 1080;
	public static final int REFRACTION_WIDTH = 1920;
	public static final int REFRACTION_HEIGHT = 1080;

	// Reflection FBO and attachments
	private int reflectionFrameBuffer;
	private int reflectionTexture;
	private int reflectionDepthBuffer;

	// Refraction FBO and attachments
	private int refractionFrameBuffer;
	private int refractionTexture;
	private int refractionDepthTexture;

	/**
	 * Initializes the reflection and refraction framebuffers. Should be called once at startup.
	 */
	public WaterFrameBuffers(WindowManager window) {
		this.window = window;
		initialiseReflectionFrameBuffer();
		initialiseRefractionFrameBuffer();
	}

	/**
	 * Cleans up all FBOs, textures, and renderbuffers. Call on shutdown.
	 */
	public void cleanUp() {
		// Delete reflection buffers
		glDeleteFramebuffers(reflectionFrameBuffer);
		glDeleteTextures(reflectionTexture);
		glDeleteRenderbuffers(reflectionDepthBuffer);
		// Delete refraction buffers
		glDeleteFramebuffers(refractionFrameBuffer);
		glDeleteTextures(refractionTexture);
		glDeleteTextures(refractionDepthTexture);
	}

	/**
	 * Binds the reflection framebuffer and sets viewport to match its size.
	 */
	public void bindReflectionFrameBuffer() {
		bindFrameBuffer(reflectionFrameBuffer, REFLECTION_WIDTH, REFLECTION_HEIGHT);
	}

	/**
	 * Binds the refraction framebuffer and sets viewport to match its size.
	 */
	public void bindRefractionFrameBuffer() {
		bindFrameBuffer(refractionFrameBuffer, REFRACTION_WIDTH, REFRACTION_HEIGHT);
	}

	/**
	 * Unbinds any custom FBO, binds the default framebuffer, and restores main viewport.
	 */
	public void unbindCurrentFrameBuffer() {
		glBindFramebuffer(GL_FRAMEBUFFER, 0);
		glViewport(0, 0, window.getWidth(), window.getHeight());
	}

	/**
	 * @return ID of the reflection color texture.
	 */
	public int getReflectionTexture() {
		return reflectionTexture;
	}

	/**
	 * @return ID of the refraction color texture.
	 */
	public int getRefractionTexture() {
		return refractionTexture;
	}

	/**
	 * @return ID of the refraction depth texture.
	 */
	public int getRefractionDepthTexture() {
		return refractionDepthTexture;
	}

	//--- Private helper methods ---//

	private void initialiseReflectionFrameBuffer() {
		reflectionFrameBuffer = createFrameBuffer();
		reflectionTexture = createTextureAttachment(REFLECTION_WIDTH, REFLECTION_HEIGHT);
		reflectionDepthBuffer = createDepthBufferAttachment(REFLECTION_WIDTH, REFLECTION_HEIGHT);
		// Unbind but do not alter main viewport
		unbindCurrentFrameBuffer();
	}

	private void initialiseRefractionFrameBuffer() {
		refractionFrameBuffer = createFrameBuffer();
		refractionTexture = createTextureAttachment(REFRACTION_WIDTH, REFRACTION_HEIGHT);
		refractionDepthTexture = createDepthTextureAttachment(REFRACTION_WIDTH, REFRACTION_HEIGHT);
		// Unbind but do not alter main viewport
		unbindCurrentFrameBuffer();
	}

	private void bindFrameBuffer(int frameBuffer, int width, int height) {
		// Ensure no texture is bound
		glBindTexture(GL_TEXTURE_2D, 0);
		glBindFramebuffer(GL_FRAMEBUFFER, frameBuffer);
		glViewport(0, 0, width, height);
	}

	private int createFrameBuffer() {
		int fbo = glGenFramebuffers();
		glBindFramebuffer(GL_FRAMEBUFFER, fbo);
		// Always render to color attachment 0
		glDrawBuffer(GL_COLOR_ATTACHMENT0);
		return fbo;
	}

	private int createTextureAttachment(int width, int height) {
		int texture = glGenTextures();
		glBindTexture(GL_TEXTURE_2D, texture);
		glTexImage2D(GL_TEXTURE_2D, 0, GL_RGB, width, height, 0, GL_RGB, GL_UNSIGNED_BYTE, (IntBuffer) null);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
		glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture, 0);
		return texture;
	}

	private int createDepthTextureAttachment(int width, int height) {
		int depthTexture = glGenTextures();
		glBindTexture(GL_TEXTURE_2D, depthTexture);
		glTexImage2D(GL_TEXTURE_2D, 0, GL_DEPTH_COMPONENT32, width, height, 0, GL_DEPTH_COMPONENT, GL_FLOAT, (IntBuffer) null);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
		glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, depthTexture, 0);
		return depthTexture;
	}

	private int createDepthBufferAttachment(int width, int height) {
		int rbo = glGenRenderbuffers();
		glBindRenderbuffer(GL_RENDERBUFFER, rbo);
		glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT, width, height);
		glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, rbo);
		return rbo;
	}
}
