package com.devgenie.core.Render;

import com.devgenie.core.Camera;
import com.devgenie.core.Shader.ShaderProgram;

import java.util.LinkedList;
import java.util.List;

public abstract class Renderer<T> {

    protected final List<T> renderList;
    protected ShaderProgram<T> shader;

    protected Renderer() {
        this.renderList = new LinkedList<>();
    }

    /**
     * Process a T that will be rendered once when calling {@link Renderer#render(Camera)}
     *
     * @param render the T to render
     */
    public void process(T render) {
        renderList.add(render);
    }

    /**
     * Returns whether any objects have been processed to render
     *
     * @return true is the render list is not empty false otherwise
     */
    public boolean anyProcessed() {
        return !renderList.isEmpty();
    }

    /**
     * Clears the render list and the points lightsCount,
     * should be called after finished rendering the scene
     */
    public void finish() {
        this.renderList.clear();
    }

    /**
     * Render all the processed objects
     *
     * @param camera the camera the use
     */
    public abstract void render(Camera camera) throws Exception;

    /**
     * Clean up the renderer
     */
    public void cleanUp() {
        shader.cleanup();
    }
}
