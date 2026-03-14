package com.devgenie.core.Particle;

import com.devgenie.core.Camera;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Render.ParticleRenderer;
import com.devgenie.core.WindowManager;
import org.joml.Matrix4f;

import java.util.*;

public class ParticleMaster {
    private static Map<ParticleTexture, List<Particle>> particles = new HashMap<>();

    public static void init(ObjectLoader loader) throws Exception {
        ParticleRenderer.create(loader);
    }

    public static void update() {
        Iterator<Map.Entry<ParticleTexture, List<Particle>>> it = particles.entrySet().iterator();
        while (it.hasNext()) {
            List<Particle> particles = it.next().getValue();
            Iterator<Particle> particleIterator = particles.iterator();
            while (particleIterator.hasNext())
            {
                Particle particle = particleIterator.next();
                boolean isAlive = particle.update();
                if (!isAlive) {
                    particleIterator.remove();
                    if (particles.isEmpty()) {
                        it.remove();
                    }
                }
            }
        }
    }

    public static void renderParticles(Camera camera) {
        ParticleRenderer.getInstance().render(camera);
    }

    public static void cleanUp() {
        ParticleRenderer.getInstance().cleanUp();
    }


    public static void addParticle(Particle particle) {
        List<Particle> list = particles.get(particle.getTexture());
        if (list == null) {
            list = new ArrayList<>();
            particles.put(particle.getTexture(), list);
        }
        list.add(particle);
    }

    public static Map<ParticleTexture, List<Particle>> getParticles() {
        return particles;
    }
}
