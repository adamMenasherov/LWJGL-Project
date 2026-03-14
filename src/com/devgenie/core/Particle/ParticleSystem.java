package com.devgenie.core.Particle;

import com.devgenie.core.WindowManager;
import org.joml.Vector3f;

public class ParticleSystem {

    private float pps;
    private float speed;
    private float gravityComplient;
    private float lifeLength;

    private ParticleTexture texture;

    // Constructor
    public ParticleSystem(ParticleTexture texture, float pps, float speed, float gravityComplient, float lifeLength) {
        this.pps = pps;
        this.texture = texture;
        this.speed = speed;
        this.gravityComplient = gravityComplient;
        this.lifeLength = lifeLength;
    }

    // Factory method
    public static ParticleSystem of(ParticleTexture texture, float pps, float speed, float gravityComplient, float lifeLength) {
        return new ParticleSystem(texture, pps, speed, gravityComplient, lifeLength);
    }

    public void generateParticles(Vector3f systemCenter) {
        float delta = WindowManager.getFrameTimeSeconds();
        float particlesToCreate = pps * delta;
        particlesToCreate = Math.min(pps, particlesToCreate);
        int count = (int) Math.floor(particlesToCreate);
        float partialParticle = particlesToCreate % 1;
        for (int i = 0; i < count; i++) {
            emitParticle(systemCenter);
        }
        if (Math.random() < partialParticle) {
            emitParticle(systemCenter);
        }
    }

    private void emitParticle(Vector3f center) {
        float dirX = (float) Math.random() * 2f - 1f;
        float dirZ = (float) Math.random() * 2f - 1f;
        Vector3f velocity = new Vector3f(dirX, 1, dirZ);
        velocity.normalize();
        velocity.mul(speed);
        new Particle(texture, new Vector3f(center), velocity, gravityComplient, lifeLength, 1, 0);
    }
}
