package com.devgenie.texture;

public class Texture {

    private final int id;

    private float shineDamper = 1, reflactiviy = 0;

    private boolean hasTrancparancy = false;
    private boolean useFakeLighting = false;

    private int numberOfRows = 1;
    private int normalMap;

    public Texture(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public float getShineDamper() {
        return shineDamper;
    }

    public void setShineDamper(float shineDamper) {
        this.shineDamper = shineDamper;
    }

    public float getReflectivity() {
        return reflactiviy;
    }

    public boolean isHasTransparency() {
        return hasTrancparancy;
    }

    public void setHasTrancparancy(boolean hasTransparency) {
        this.hasTrancparancy = hasTransparency;
    }

    public void setReflectivity(float reflectivity) {
        this.reflactiviy = reflectivity;
    }

    public boolean isUseFakeLighting() {
        return useFakeLighting;
    }

    public void setUseFakeLighting(boolean useFakeLighting) {
        this.useFakeLighting = useFakeLighting;
    }

    public int getNumberOfRows() {
        return numberOfRows;
    }

    public int getNormalMap() {
        return normalMap;
    }

    public void setNumberOfRows(int numberOfRows) {
        this.numberOfRows = numberOfRows;
    }

    public void setNormalMap(int normalMap) {
        this.normalMap = normalMap;
    }
}
