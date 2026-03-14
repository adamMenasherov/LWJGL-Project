package com.devgenie.tests;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.ObjectUtils.Fog;
import com.devgenie.core.*;
import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Entity.Model;
import com.devgenie.core.Entity.Player;
import com.devgenie.core.Inputs.MouseInput;
import com.devgenie.core.Particle.ParticleMaster;
import com.devgenie.core.Particle.ParticleSystem;
import com.devgenie.core.Particle.ParticleTexture;
import com.devgenie.core.Utils.Consts;
import com.devgenie.core.Utils.FBO_Mode;
import com.devgenie.core.Utils.MathObjects.Vector3;
import com.devgenie.core.Water.WaterFrameBuffers;
import com.devgenie.core.Water.WaterTile;
import com.devgenie.core.guis.Gui;
import com.devgenie.texture.TerrainTexture;
import com.devgenie.texture.TerrainTexturePack;
import com.devgenie.texture.Texture;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Render.MasterRenderer;
import com.devgenie.core.Terrains.Terrain;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.*;

public class Scene implements ISceneLogic {
    private Random random = new Random();
    private final ObjectLoader loader;
    private final WindowManager window;
    private MasterRenderer renderer;
    private WaterFrameBuffers fbos;

    private List<Entity> entities = new ArrayList<>();
    private List<Terrain> terrains = new ArrayList<>();
    private List<Gui> guis = new ArrayList<>();
    private List<WaterTile> waters = new ArrayList<>();
    private List<Light> lights = new ArrayList<>();
    private Player mainPlayer;
    private ParticleSystem particleSystem;
    private ParticleTexture particleTexture;

    private Camera camera;
    Vector3f cameraInc;

    private final float MAX_RENDER_DISTANCE = 200f;
    private final float MAX_RENDER_DISTANCE_SQ = MAX_RENDER_DISTANCE * MAX_RENDER_DISTANCE;

    public Scene()
    {
        window = Launcher.getWindow();
        loader = new ObjectLoader();
        cameraInc = Vector3.of(0, 0, 0);
        lights.add(Light.of(Vector3.of(4000, 3000, 3000), Vector3.of(0.75f, 0.75f, 0.75f)));
    }

    @Override
    public void init() throws Exception {
        fbos = new WaterFrameBuffers(window);
        renderer = new MasterRenderer(fbos);
        ParticleMaster.init(loader);

        TerrainTexturePack texturePack = TerrainTexturePack.of()
                .setBackgroundTexture("grassy.png")
                .setRTexture("dirt.png")
                .setBTexture("path.png")
                .setGTexture("pinkFlowers.png").create();

        TerrainTexture blendMap = TerrainTexture.of("blendMap.png");
        terrains.add(Terrain.of(0, -1, texturePack, blendMap, "heightMap.png"));


        for (int j = -5; j < 5; j++)
        {
            for (int i = -5; i < 5; i++)
            {
                terrains.add(new Terrain(i,j, texturePack, blendMap, "heightMap.png"));
            }
        }

        Model mainPlayerModel = Model.of("\\models\\person.obj", "playerTexture.png", loader);
        mainPlayer = Player.of(mainPlayerModel, Vector3.of(80, 10, -80), Vector3.of(0, 0,0), 1);
        entities.add(mainPlayer);
        camera = Camera.of(mainPlayer);
        mainPlayerModel.getTexture().setHasTrancparancy(true);
        Texture tex = entities.getFirst().getModel().getTexture();
        tex.setShineDamper(10);
        tex.setReflectivity(1);
        loadMoreModels();
        waters.add(WaterTile.of(75, -50, 0));
    }


    private void loadMoreModels() throws Exception
    {
        Model tree = Model.of("\\models\\BigTree.obj", "bark_0004.jpg", loader);
        Model lamp = Model.of("\\models\\lamp.obj", "lamp.png", loader);

        for (Terrain terrain: terrains)
        {
            for (int i = 0; i < 75; i++)
            {
                float entityX = random.nextFloat((int)terrain.getX(), (int)(terrain.getX() + Terrain.getSize()));
                float entityZ = random.nextFloat((int)terrain.getZ(), (int)(terrain.getZ() + Terrain.getSize()));
                float entityY = terrain.getHeight(entityX, entityZ);
                entities.add(Entity.of(tree, new Vector3f(entityX, entityY, entityZ), new Vector3f(0, 0, 0), 3));
            }
        }

        entities.add(Entity.of(lamp, new Vector3f(185, -4.7f, -293), new Vector3f(0, 0, 0), 1));
        entities.add(Entity.of(lamp, new Vector3f(370, 4.2f, -300), new Vector3f(0, 0, 0), 1));
        entities.add(Entity.of(lamp, new Vector3f(293, -6.8f, -305), new Vector3f(0, 0, 0), 1));

        particleTexture = ParticleTexture.of(ObjectLoader.loadTexture("box.png"), 1);

        particleSystem = ParticleSystem.of(particleTexture, 150, 40, 1, 4);
        particleSystem.generateParticles(mainPlayer.getPos());
    }

    @Override
    public void input() {
        mainPlayer.move(Terrain.findCurrentTerrain(mainPlayer.getPos().x, mainPlayer.getPos().z, terrains));
    }

    @Override
    public void update(float interval, MouseInput mouseInput) {
        camera.move();
        Vector3f playerPos = mainPlayer.getPos();
        particleSystem.generateParticles(mainPlayer.getPos());
        ParticleMaster.update();


        for (Entity e : entities) {
            if (playerPos.distanceSquared(e.getPos()) <= Consts.Z_FAR) {
                e.process();
            }
        }
        for (Terrain t : terrains) {
            float centerX = (t.getX() + Terrain.getSize()) / 2f;
            float centerZ = (t.getZ() + Terrain.getSize()) / 2f;
            Vector3f center = Vector3.of(centerX, playerPos.y, centerZ);
            if (playerPos.distanceSquared(center) <= Consts.Z_FAR) {
                t.process();
            }
        }
        for (Gui gui: guis)
        {
            gui.process();
        }

        for (WaterTile w : waters) {
            float centerX = (w.getX() + WaterTile.TILE_SIZE) / 2f;
            float centerZ = (w.getZ() + WaterTile.TILE_SIZE) / 2f;
            Vector3f center = Vector3.of(centerX, playerPos.y, centerZ);
            if (playerPos.distanceSquared(center) <= Consts.Z_FAR) {
                w.process();
            }
        }
    }

    public void renderToFBOS(Camera camera) throws Exception {
        GL11.glEnable(GL30.GL_CLIP_DISTANCE0);
        fbos.bindReflectionFrameBuffer();
        float distance = 2 * (camera.getPosition().y - waters.getFirst().getHeight());
        camera.getPosition().y -= distance;
        camera.invertPitch();
        renderer.fboRender(lights.getFirst(), lights, camera, ClipPlane.ofAbove(waters.getFirst().getHeight()), FBO_Mode.REFLECTION);
        fbos.unbindCurrentFrameBuffer();
        camera.getPosition().y += distance;
        camera.invertPitch();

        fbos.bindRefractionFrameBuffer();
        renderer.fboRender(lights.getFirst(), lights, camera, ClipPlane.ofBelow(waters.getFirst().getHeight()), FBO_Mode.REFRACTION);
        fbos.unbindCurrentFrameBuffer();

        GL11.glDisable(GL30.GL_CLIP_DISTANCE0);
    }


    @Override
    public void render() throws Exception {
        renderToFBOS(camera);
        renderer.render(lights.getFirst(), lights, camera, ClipPlane.ofBelow(15), new Fog());
    }

    @Override
    public void cleanup() {
        fbos.cleanUp();
        renderer.cleanUp();
        loader.cleanup();
    }
}
