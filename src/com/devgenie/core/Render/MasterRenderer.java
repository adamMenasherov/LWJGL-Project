package com.devgenie.core.Render;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.ObjectUtils.Fog;
import com.devgenie.core.Camera;
import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Entity.Model;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Particle.ParticleMaster;
import com.devgenie.core.Terrains.Terrain;
import com.devgenie.core.Utils.FBO_Mode;
import com.devgenie.core.Water.WaterFrameBuffers;
import com.devgenie.core.Water.WaterTile;
import com.devgenie.core.guis.Gui;
import org.lwjgl.opengl.GL11;

import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MasterRenderer  {
    private List<Renderer> renderers;
    private List<Renderer3D> renderers3D;
    private List<Renderer2D> renderers2D;
    private List<Renderer3D> renderersFBO;

    private ObjectLoader loader = new ObjectLoader();

    public MasterRenderer(WaterFrameBuffers fbo) throws Exception {
        renderers = new ArrayList<>();
        renderers3D = new ArrayList<>();
        renderers2D = new ArrayList<>();
        renderersFBO = new ArrayList<>();

        ParticleRenderer.init(loader);
        addRenderer(EntityRenderer.init());
        addRenderer(TerrainRenderer.init());
        addRenderer(GuiRenderer.init(loader));
        addRenderer(SkyBoxRenderer.init(loader));
        addRenderer(WaterRenderer.init(loader, fbo));

        addRendererFBO(SkyBoxRenderer.init(loader));
        addRendererFBO(EntityRenderer.init());
        addRendererFBO(TerrainRenderer.init());
    }

    public static void enableCulling()
    {
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_BACK);
    }

    public static void disableCulling()
    {
        GL11.glDisable(GL11.GL_CULL_FACE);
    }


    public void render(Light sun, List<Light> lights, Camera camera, ClipPlane plane, Fog fog) throws Exception {
        clear(); // Clearing the screen before rendering
        setSun(sun);
        setFog(fog);
        setClipPlane(plane);
        setLights(lights);

        renderers3D.forEach(renderer -> {
            try {
                renderer.render(camera);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        ParticleMaster.renderParticles(camera);
        renderers2D.forEach(renderer -> {renderer.render(camera);});
        finish();
    }

    public void fboRender(Light sun, List<Light> lights, Camera camera, ClipPlane clipPlane, FBO_Mode mode) throws Exception {
        clear(); // Clearing the screen before rendering
        setSun(sun);
        setClipPlane(clipPlane);
        setLights(lights);

        List<Renderer3D> renderersWithoutTerrain = renderersFBO.subList(0, renderers3D.size() - 1);
        Renderer3D<Terrain> terrainRenderer = (Renderer3D<Terrain>)renderers3D.get(renderers3D.size() - 1);
        renderersWithoutTerrain.forEach(renderer -> {
            try {
                renderer.render(camera);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        if (mode == FBO_Mode.REFRACTION)
            terrainRenderer.render(camera);
    }

    public void cleanUp() {
       renderers.forEach(Renderer::cleanUp);
       ParticleMaster.cleanUp();
    }

    public void clear() {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
    }


    private void addRenderer(Renderer3D<?> renderer) {
        if (!renderers.contains(renderer)) {
            renderers.add(renderer);
            renderers3D.add(renderer);
        }
    }

    private void addRenderer(Renderer2D<?> renderer) {
        if (!renderers.contains(renderer)) {
            renderers.add(renderer);
            renderers2D.add(renderer);
        }
    }

    private void addRendererFBO(Renderer3D<?> renderer) {
        if (!renderersFBO.contains(renderer)) {
            renderersFBO.add(renderer);
        }
    }

    public void setFog(Fog fog) {
        for (Renderer3D<?> renderer : renderers3D) {
            renderer.setFog(fog);
        }
    }

    public void setSun(Light sun) {
        for (Renderer3D<?> renderer : renderers3D) {
            renderer.setSun(sun);
        }
    }

    public void setClipPlane(ClipPlane plane) {
        for (Renderer3D<?> renderer : renderers3D) {
            renderer.setClipPlane(plane);
        }
    }

    public void setLights(List<Light> lights) {
        for (Renderer3D<?> renderer : renderers3D) {
            for (Light light : lights) {
                renderer.addLight(light);
            }
        }
    }

    public void finish() {
        renderers.forEach(Renderer::finish);
    }
}
