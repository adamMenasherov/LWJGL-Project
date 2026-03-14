package com.devgenie.core;

import com.devgenie.core.Entity.Player;
import com.devgenie.core.Inputs.MouseInput;
import org.joml.Vector3f;

public class Camera {

    private Vector3f position = new Vector3f(0, 0, 0);
    private Vector3f rotation = new Vector3f(0, 0, 0);

    private Player player;
    private MouseInput mouse;

    private float distanceFromPlayer = 50;
    private float angleAroundPlayer = 0;
    private float pitch = 20;
    private float yaw;
    private float roll;

    // Constructor with player
    public Camera(Player player) {
        this.player = player;
        this.mouse = EngineManager.getMouseInput();
    }

    // Constructor with default position
    public Camera() {
        position = new Vector3f(250, 0, 430);
        rotation = new Vector3f(0, 0, 0);
        this.mouse = EngineManager.getMouseInput();
    }

    // Constructor with custom position and rotation
    public Camera(Vector3f position, Vector3f rotation) {
        this.position = position;
        this.rotation = rotation;
        this.mouse = EngineManager.getMouseInput();
    }

    // Factory method for constructor with player
    public static Camera of(Player player) {
        return new Camera(player);
    }

    // Factory method for default camera
    public static Camera of() {
        return new Camera();
    }

    // Factory method for custom position and rotation
    public static Camera of(Vector3f position, Vector3f rotation) {
        return new Camera(position, rotation);
    }

    public void move() {
        calculateZoom();
        calculateAngleAroundPlayer();
        calculatePitch();

        float horizontalDistance = calculateHorizontalDistance();
        float verticalDistance = calculateVerticalDistance();
        calculateCameraPosition(horizontalDistance, verticalDistance);
    }

    private void calculateCameraPosition(float horizontalDistance, float verticalDistance) {
        float theta = player.getRotation().y + angleAroundPlayer;
        float offsetX = (float) (horizontalDistance * Math.sin(Math.toRadians(theta)));
        float offsetZ = (float) (horizontalDistance * Math.cos(Math.toRadians(theta)));

        position.x = player.getPos().x - offsetX;
        position.z = player.getPos().z - offsetZ;
        position.y = player.getPos().y + verticalDistance;
        rotation.y = 180 - theta;
    }

    private float calculateHorizontalDistance() {
        return (float) (distanceFromPlayer * Math.cos(Math.toRadians(pitch)));
    }

    private float calculateVerticalDistance() {
        return (float) (distanceFromPlayer * Math.sin(Math.toRadians(pitch)));
    }

    private void calculateZoom() {
        float zoomLevel = mouse.getY_SCROLL_OFFSET() * 1f;
        distanceFromPlayer = Math.min(Math.max(distanceFromPlayer - zoomLevel, 0), 150);
        mouse.setY_SCROLL_OFFSET(0);
    }

    private void calculatePitch() {
        float rawDeltaY = (float) mouse.getY_POS_OFFSET();
        mouse.setY_POS_OFFSET(0);

        float pitchChange = rawDeltaY * 0.1f;
        float newPitch = pitch - pitchChange;
        newPitch = Math.max(Math.min(newPitch, 179), 1);

        if (newPitch != 179 && newPitch != 1) {
            rotation.x -= pitchChange;
        }
        pitch = newPitch;
    }

    private void calculateAngleAroundPlayer() {
        float angleChange = (float) mouse.getX_POS_OFFSET() * 0.3f;
        mouse.setX_POS_OFFSET(0);
        angleAroundPlayer -= angleChange;
    }

    public void invertPitch() {
        pitch = -pitch;
        rotation.x = -rotation.x;
    }

    public void setPosition(float x, float y, float z) {
        this.position.set(x, y, z);
    }

    public void setRotation(float x, float y, float z) {
        this.rotation.set(x, y, z);
    }

    public void moveRotation(float x, float y, float z) {
        this.rotation.x += x;
        this.rotation.y += y;
        this.rotation.z += z;
    }

    public Vector3f getPosition() {
        return position;
    }

    public Vector3f getRotation() {
        return rotation;
    }
}
