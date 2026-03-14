package com.devgenie.core.Render;

import com.devgenie.core.Camera;

public abstract class Renderer2D<T> extends Renderer<T> {

    @Override
    public final void render(Camera camera) {
        render();
    }

    /**
     * Render the processed objects, No camera is needed because it is a 2D renderer
     */
    public abstract void render();
}
