package com.devgenie.core.Water;

import com.devgenie.core.Render.WaterRenderer;

public class WaterTile {

	public static final float TILE_SIZE = 250;

	private float height;
	private float x, z;

	// Constructor
	public WaterTile(float centerX, float centerZ, float height) {
		this.x = centerX;
		this.z = centerZ;
		this.height = height;
	}

	// Factory method
	public static WaterTile of(float centerX, float centerZ, float height) {
		return new WaterTile(centerX, centerZ, height);
	}

	public float getHeight() {
		return height;
	}

	public float getX() {
		return x;
	}

	public float getZ() {
		return z;
	}

	public void process()
	{
		WaterRenderer.getInstance().process(this);
	}
}
