package com.devgenie.core.Terrains;

import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Entity.Model;
import com.devgenie.core.Entity.Player;
import com.devgenie.core.ObjectLoader;
import com.devgenie.core.Render.TerrainRenderer;
import com.devgenie.core.Utils.Maths;
import com.devgenie.texture.TerrainTexture;
import com.devgenie.texture.TerrainTexturePack;
import org.joml.Vector2f;
import org.joml.Vector3f;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;

public class Terrain {

    private static final float SIZE = 800;
    private static final float MAX_HEIGHT = 40;
    private static final float MIN_HEIGHT = -40;
    private static final float MAX_PIXEL_COLOR = (float)Math.pow(256, 3);

    private float x, z;
    private Model model;
    private TerrainTexturePack texturePack;
    private TerrainTexture blendMap;
    private ObjectLoader loader;

    private float[][] heights;

    public static Terrain of(int gridX, int gridZ, TerrainTexturePack texturePack, TerrainTexture blendMap, String heightMap) throws Exception {
        return new Terrain(gridX, gridZ, texturePack, blendMap, heightMap);
    }

    public Terrain(int gridX, int gridZ, TerrainTexturePack texturePack, TerrainTexture blendMap, String heightMap) throws Exception
    {
        this.texturePack = texturePack;
        this.blendMap = blendMap;
        this.loader = new ObjectLoader();
        this.model = generateTerrain(heightMap);
        this.x = gridX * SIZE;
        this.z = gridZ * SIZE;
    }

    private Model generateTerrain(String heightMap) throws Exception {
        BufferedImage image = null;
        InputStream imageStream = Terrain.class.getClassLoader().getResourceAsStream(heightMap);
        try
        {
            image = ImageIO.read(imageStream);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        int VERTEX_COUNT = image.getHeight();
        heights = new float[VERTEX_COUNT][VERTEX_COUNT];

        int count = VERTEX_COUNT * VERTEX_COUNT;
        float[] vertices = new float[count * 3];
        float[] normals = new float[count * 3];
        float[] textureCoords = new float[count*2];
        int[] indices = new int[6*(VERTEX_COUNT-1)*(VERTEX_COUNT-1)];
        int vertexPointer = 0;
        for(int i=0;i<VERTEX_COUNT;i++){
            for(int j=0;j<VERTEX_COUNT;j++){
                vertices[vertexPointer*3] = (float)j/((float)VERTEX_COUNT - 1) * SIZE;
                float height = getHeight(j, i, image);
                heights[j][i] = height;
                vertices[vertexPointer*3+1] = height;
                vertices[vertexPointer*3+2] = (float)i/((float)VERTEX_COUNT - 1) * SIZE;
                Vector3f normal = calculateNormal(j, i, image);
                normals[vertexPointer*3] = normal.x;
                normals[vertexPointer*3+1] = normal.y;
                normals[vertexPointer*3+2] = normal.z;
                textureCoords[vertexPointer*2] = (float)j/((float)VERTEX_COUNT - 1);
                textureCoords[vertexPointer*2+1] = (float)i/((float)VERTEX_COUNT - 1);
                vertexPointer++;
            }
        }
        int pointer = 0;
        for(int gz=0;gz<VERTEX_COUNT-1;gz++){
            for(int gx=0;gx<VERTEX_COUNT-1;gx++){
                int topLeft = (gz*VERTEX_COUNT)+gx;
                int topRight = topLeft + 1;
                int bottomLeft = ((gz+1)*VERTEX_COUNT)+gx;
                int bottomRight = bottomLeft + 1;
                indices[pointer++] = topLeft;
                indices[pointer++] = bottomLeft;
                indices[pointer++] = topRight;
                indices[pointer++] = topRight;
                indices[pointer++] = bottomLeft;
                indices[pointer++] = bottomRight;
            }
        }
        return loader.loadModel(vertices, textureCoords, normals, indices);
    }

    private Vector3f calculateNormal(int x, int z, BufferedImage image) {
        float heightL = getHeight(x-1, z, image);
        float heightR = getHeight(x+1, z, image);
        float heightD = getHeight(x, z-1, image);
        float heightU = getHeight(x, z + 1, image);
        Vector3f normal = new Vector3f(heightL-heightR, 2f, heightD - heightU);
        normal.normalize();

        return normal;
    }

    public Model getModel() {
        return model;
    }

    public void setModel(Model model) {
        this.model = model;
    }

    public float getZ() {
        return z;
    }

    public void setZ(float z) {
        this.z = z;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public TerrainTexture getBlendMap() {
        return blendMap;
    }

    public TerrainTexturePack getTexturePack() {
        return texturePack;
    }

    private float getHeight(int x, int z, BufferedImage image) {
        if (x < 0 || x >= image.getHeight() || z < 0 || z >= image.getHeight()) return 0;

        float height = image.getRGB(x,z);
        height += MAX_PIXEL_COLOR / 2f;
        height /= MAX_PIXEL_COLOR / 2f;
        height *= MAX_HEIGHT;

        return height;
    }

    public float getHeight(float worldX, float worldZ) {
        float answer;

        float terrainX = worldX - this.x;
        float terrainZ = worldZ - this.z;
        float gridSquareSize = SIZE / ((float) heights.length - 1);
        int gridX = (int)Math.floor(terrainX / gridSquareSize);
        int gridZ = (int)Math.floor(terrainZ / gridSquareSize);

        // If the local position is not contained in the terrain, the height will be zero.
        if (gridX >= heights.length -1 || gridZ >= heights.length - 1 || gridX < 0 || gridZ < 0)
        {
            return 0;
        }

        float xCoord = (terrainX % gridSquareSize) / gridSquareSize;
        float zCoord = (terrainZ % gridSquareSize) / gridSquareSize;
        if (xCoord <= (1-zCoord)) {
            answer = Maths.barryCentric(new Vector3f(0, heights[gridX][gridZ], 0), new Vector3f(1,
                            heights[gridX + 1][gridZ], 0), new Vector3f(0,
                            heights[gridX][gridZ + 1], 1), new Vector2f(xCoord, zCoord));

        }
        else{
            answer = Maths.barryCentric(new Vector3f(1, heights[gridX + 1][gridZ], 0), new Vector3f(1,
                            heights[gridX + 1][gridZ + 1], 1), new Vector3f(0,
                            heights[gridX][gridZ + 1], 1), new Vector2f(xCoord, zCoord));

        }

        return answer;
    }


    public static Terrain findCurrentTerrain(float xPos, float zPos, List<Terrain> terrains)
    {
        for (Terrain terrain : terrains) {
            if (entityOnTerrain(xPos, zPos, terrain)) {
                return terrain;
            }
        }

        return terrains.getFirst();
    }

    private static boolean entityOnTerrain(float xPos, float zPos, Terrain terrain)
    {
        boolean xFit = xPos >= terrain.x && xPos <= terrain.x + SIZE;
        boolean zFit = zPos >= terrain.z && zPos <= terrain.z + SIZE;

        return xFit && zFit;
    }

    public static float getSize() {
        return SIZE;
    }

    public void process() {
        TerrainRenderer.getInstance().process(this);
    }

}
