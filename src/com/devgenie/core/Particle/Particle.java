package com.devgenie.core.Particle;


import com.devgenie.core.Render.ParticleRenderer;
import com.devgenie.core.Utils.Consts;
import com.devgenie.core.Utils.Consts.*;
import com.devgenie.core.WindowManager;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.awt.*;

public class Particle {

    private Vector3f position;
    private Vector3f velocity;
    private float gravityEffect;
    private float lifeLength;
    private float scale;
    private float rotation;

    private ParticleTexture texture;

    private Vector2f texOffset1 = new Vector2f();
    private Vector2f texOffset2 = new Vector2f();
    private float blendFactor;

    private float elapsedTime = 0;

    public Particle(ParticleTexture texture,Vector3f position, Vector3f velocity, float gravityEffect, float lifeLength, float scale, float rotation) {
        this.position = position;
        this.velocity = velocity;
        this.gravityEffect = gravityEffect;
        this.lifeLength = lifeLength;
        this.scale = scale;
        this.rotation = rotation;
        this.texture = texture;
        ParticleMaster.addParticle(this);
    }

    public Particle(Vector3f position, Vector3f velocity, float rotation, float scale, float lifeLength, float gravityEffect) {
        this.rotation = rotation;
        this.scale = scale;
        this.lifeLength = lifeLength;
        this.gravityEffect = gravityEffect;
        this.velocity = velocity;
        this.position = position;
        ParticleMaster.addParticle(this);
    }

    public Vector2f getTexOffset1() {
        return texOffset1;
    }

    public Vector2f getTexOffset2() {
        return texOffset2;
    }

    public float getBlendFactor() {
        return blendFactor;
    }

    public Vector3f getVelocity() {
        return velocity;
    }

    public float getScale() {
        return scale;
    }

    public float getRotation() {
        return rotation;
    }

    public boolean update() {
        velocity.y += -Consts.Gravity * gravityEffect * WindowManager.getFrameTimeSeconds();
        Vector3f change = new Vector3f(velocity.x, velocity.y, velocity.z);
        change.mul(WindowManager.getFrameTimeSeconds());
        position.add(change);
        updateTextureCoordInfo();
        elapsedTime += WindowManager.getFrameTimeSeconds();
        return elapsedTime <= lifeLength;
    }

    public Vector3f getPosition() {
        return position;
    }

    public ParticleTexture getTexture() {
        return texture;
    }

    private void updateTextureCoordInfo()
    {
        float lifeFactor = elapsedTime / lifeLength;
        int stageCount = texture.getNumberOfRows() * texture.getNumberOfRows();
        float atlasProgression = lifeFactor * stageCount;
        int index1 = (int)Math.floor(atlasProgression);
        int index2 = index1 < stageCount - 1 ? index1 + 1: index1;
        this.blendFactor = atlasProgression % 1;
        setTextureOffset(texOffset1, index1);
        setTextureOffset(texOffset2, index2);
    }

    private void setTextureOffset(Vector2f offset, int index)
    {
        int column = index % texture.getNumberOfRows();
        int row = index / texture.getNumberOfRows();
        offset.x = (float)column / texture.getNumberOfRows();
        offset.y = (float) row / texture.getNumberOfRows();
    }
}
