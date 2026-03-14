package com.devgenie.core.Render;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.ObjectUtils.Fog;
import com.devgenie.core.Camera;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Particle.Particle;
import com.devgenie.core.Particle.ParticleTexture;
import com.devgenie.core.Shader.ShaderProgram;
import com.devgenie.core.WindowManager;
import com.devgenie.tests.Launcher;
import com.sun.jdi.connect.LaunchingConnector;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public abstract class Renderer3D<T> extends Renderer<T> {

    protected final List<Light> lights;
    protected WindowManager window;

    protected float renderingRadius = 1000;
    protected ClipPlane clipPlane = ClipPlane.NONE;
    protected float shadowDistance = 0;
    protected float shadowPower = 0;
    protected Fog fog = Fog.NONE;
    protected Light sun;


    protected Renderer3D() {
        this.lights = new LinkedList<>();
        this.window = Launcher.getWindow();
    }

    @Override
    public void finish() {
        super.finish();
        this.lights.clear();
    }

    /**
     * Process a point light that will be rendered when calling {@link Renderer#render(Camera)}
     *
     * @param pointLight the point light to render
     */
    public void addLight(Light pointLight) {
        lights.add(pointLight);
    }

    /**
     * Sets the radius of the rendering
     *
     * @param radius the rendering radius
     */
    public void setRenderingRadius(float radius) {
        this.renderingRadius = radius;
    }

    /**
     * Sets the clip plane of the renderer
     *
     * @param clipPlane the clip plane
     */
    public void setClipPlane(ClipPlane clipPlane) {
        this.clipPlane = clipPlane;
    }

    /**
     * Sets the distance that shadows will appear
     *
     * @param shadowDistance the distance
     */
    public void setShadowDistance(float shadowDistance) {
        this.shadowDistance = shadowDistance;
    }

    /**
     * Sets the shadow power of the renderer
     *
     * @param shadowPower the shadow power
     */
    public void setShadowPower(float shadowPower) {
        this.shadowPower = shadowPower;
    }

    /**
     * Sets the fog of the renderer
     *
     * @param fog the fog
     */
    public void setFog(Fog fog) {
        this.fog = fog;
    }

    public void setSun(Light sun) {
        this.sun = sun;
    }

    public void render(Map<ParticleTexture, List<Particle>> particles, Camera camera) {}

}
