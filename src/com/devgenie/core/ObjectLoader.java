package com.devgenie.core;

import com.devgenie.core.Entity.Model;
import com.devgenie.core.Utils.Utils;
import com.devgenie.texture.TextureData;
import de.matthiasmann.twl.utils.PNGDecoder;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3i;
import org.lwjgl.opengl.*;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

public class ObjectLoader {

    private List<Integer> vaos = new ArrayList<>();
    private List<Integer> vbos = new ArrayList<>();
    private List<Integer> textures = new ArrayList<>();

    public Model loadOBJModel(String fileName) throws Exception {
        List<String> lines = Utils.readFileLines(fileName);

        List<Vector3f> vertices = new ArrayList<>();
        List<Vector2f> textures = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        List<Vector3i> faces = new ArrayList<>();

        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] tokens = line.split("\\s+");
            try {
                switch (tokens[0]) {
                    case "v":
                        if (tokens.length != 4) {
                            throw new OBJFormatException("Invalid vertex definition at line " + lineNumber + ": " + line);
                        }
                        vertices.add(new Vector3f(
                                parseFloat(tokens[1], lineNumber),
                                parseFloat(tokens[2], lineNumber),
                                parseFloat(tokens[3], lineNumber)
                        ));
                        break;
                    case "vt":
                        if (tokens.length != 3) {
                            throw new OBJFormatException("Invalid texture coordinate at line " + lineNumber + ": " + line);
                        }
                        textures.add(new Vector2f(
                                parseFloat(tokens[1], lineNumber),
                                parseFloat(tokens[2], lineNumber)
                        ));
                        break;
                    case "vn":
                        if (tokens.length != 4) {
                            throw new OBJFormatException("Invalid normal definition at line " + lineNumber + ": " + line);
                        }
                        normals.add(new Vector3f(
                                parseFloat(tokens[1], lineNumber),
                                parseFloat(tokens[2], lineNumber),
                                parseFloat(tokens[3], lineNumber)
                        ));
                        break;
                    case "f":
                        if (tokens.length < 4) {
                            throw new OBJFormatException("Face with fewer than 3 vertices at line " + lineNumber + ": " + line);
                        }
                        for (int i = 1; i < tokens.length; i++) {
                            processFace(tokens[i], faces, lineNumber);
                        }
                        break;
                    default:
                        // ignore other directives
                        break;
                }
            } catch (NumberFormatException e) {
                throw new OBJFormatException("Number format error at line " + lineNumber + ": " + e.getMessage(), e);
            }
        }

        // Convert lists to arrays
        float[] verticesArr = new float[vertices.size() * 3];
        for (int i = 0; i < vertices.size(); i++) {
            Vector3f v = vertices.get(i);
            verticesArr[i * 3] = v.x;
            verticesArr[i * 3 + 1] = v.y;
            verticesArr[i * 3 + 2] = v.z;
        }

        float[] texCoordArr = new float[vertices.size() * 2];
        float[] normalArr = new float[vertices.size() * 3];
        List<Integer> indices = new ArrayList<>();

        for (Vector3i face : faces) {
            processVertex(face.x, face.y, face.z, textures, normals, indices, texCoordArr, normalArr);
        }

        int[] indicesArr = indices.stream().mapToInt(Integer::intValue).toArray();

        return loadModel(verticesArr, texCoordArr, normalArr, indicesArr);
    }

    private static float parseFloat(String token, int lineNumber) throws OBJFormatException {
        try {
            return Float.parseFloat(token);
        } catch (NumberFormatException e) {
            throw new OBJFormatException("Invalid float value \"" + token + "\" at line " + lineNumber, e);
        }
    }

    private static void processFace(String token, List<Vector3i> faces, int lineNumber) throws OBJFormatException {
        String[] parts = token.split("/");
        int p, t = -1, n = -1;
        try {
            p = Integer.parseInt(parts[0]) - 1;
        } catch (NumberFormatException e) {
            throw new OBJFormatException("Invalid vertex index in face at line " + lineNumber + ": " + token, e);
        }
        if (parts.length > 1 && !parts[1].isEmpty()) {
            try {
                t = Integer.parseInt(parts[1]) - 1;
            } catch (NumberFormatException e) {
                throw new OBJFormatException("Invalid texture index in face at line " + lineNumber + ": " + token, e);
            }
        }
        if (parts.length > 2) {
            try {
                n = Integer.parseInt(parts[2]) - 1;
            } catch (NumberFormatException e) {
                throw new OBJFormatException("Invalid normal index in face at line " + lineNumber + ": " + token, e);
            }
        }
        faces.add(new Vector3i(p, t, n));
    }

    private static void processVertex(int pos, int texCoords, int normal, List<Vector2f> texCoordList,
                                      List<Vector3f> normalList, List<Integer> indicesList,
                                      float[] texCoordArr, float[] normalArr) throws OBJFormatException {
        if (pos < 0 || pos >= (texCoordArr.length / 2)) // Checking if pos is out of bounds
        {
            throw new OBJFormatException("Vertex index out of bounds: " + pos);
        }
        indicesList.add(pos);
        if (texCoords >= 0) {
            if (texCoords >= texCoordList.size()) {
                throw new OBJFormatException("Texture coordinate index out of bounds: " + texCoords);
            }
            Vector2f t = texCoordList.get(texCoords);
            texCoordArr[pos * 2] = t.x;
            texCoordArr[pos * 2 + 1] = 1 - t.y;
        }
        if (normal >= 0) {
            if (normal >= normalList.size()) {
                throw new OBJFormatException("Normal index out of bounds: " + normal);
            }
            Vector3f nVec = normalList.get(normal);
            normalArr[pos * 3] = nVec.x;
            normalArr[pos * 3 + 1] = nVec.y;
            normalArr[pos * 3 + 2] = nVec.z;
        }
    }

    // Exception class for OBJ format errors
    public static class OBJFormatException extends Exception {
        public OBJFormatException(String message) {
            super(message);
        }
        public OBJFormatException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public Model loadModel(float[] vertices, float[] textureCoordinates, float[] normals, int[] indices) throws Exception {
        int id = createVAO(); // Creating the VAO (The real symbol of the model)
        // Populating buffers (indices buffer, VBO that contains the vertices and texture coordinates)
        storeIndicesBuffer(indices);
        storeDataInAttribList(0, 3, vertices);
        storeDataInAttribList(1, 2, textureCoordinates);
        storeDataInAttribList(2, 3, normals);
        unbind();
        return Model.of(id, indices.length); // Returning a model with the VAO ID and vertexCount of the amount of indices
    }


    public Model loadModel(float[] vertices, float[] textureCoordinates, float[] normals, int[] indices, float[] tangents) throws Exception {
        int id = createVAO(); // Creating the VAO (The real symbol of the model)
        // Populating buffers (indices buffer, VBO that contains the vertices and texture coordinates)
        storeIndicesBuffer(indices);
        storeDataInAttribList(0, 3, vertices);
        storeDataInAttribList(1, 2, textureCoordinates);
        storeDataInAttribList(2, 3, normals);
        storeDataInAttribList(3, 3, tangents);
        unbind();
        return Model.of(id, indices.length); // Returning a model with the VAO ID and vertexCount of the amount of indices
    }

    public Model loadModel(float[] positions, int dim) throws Exception {
        int id = createVAO();
        storeDataInAttribList(0, dim, positions);
        unbind();
        return Model.of(id, positions.length/dim);
    }


    public int loadCubeMap(String[] textureFiles, String dir) {
        int texID = GL11.glGenTextures(); // Creating texture and activating it
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP, texID);// Binding the CubeMap texture

        // Going over all the textures and uploading them to the cubeMap.
        for (int i=0; i< textureFiles.length; i++) {
            TextureData data = decodeTextureFile("resources" + dir + textureFiles[i] + ".png");
            GL11.glTexImage2D(GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X + i, 0, GL11.GL_RGBA, data.getWidth(), data.getHeight(), 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, data.getBuffer());
        }

        GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        textures.add(texID); // Adding the texture to the textures list
        return texID;
    }


    private TextureData decodeTextureFile(String fileName) {
        int width = 0;
        int height = 0;
        ByteBuffer buffer = null;
        try {
            FileInputStream in = new FileInputStream(fileName);
            PNGDecoder decoder = new PNGDecoder(in);
            width = decoder.getWidth();
            height = decoder.getHeight();
            buffer = ByteBuffer.allocateDirect(4 * width * height);
            decoder.decode(buffer, width * 4, PNGDecoder.Format.RGBA);
            buffer.flip();
            in.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Tried to load texture " + fileName + ", didn't work");
            System.exit(-1);
        }
        return new TextureData(buffer, width, height);
    }

    public static int loadTexture(String filename) throws Exception {
        // Attributes of image. Width, height and a byteBuffer to store image data
        String fullFileName = "C:\\Users\\User\\IdeaProjects\\TutorialWithJWLGL\\textures\\" + filename;
        int width, height;
        ByteBuffer buffer;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Allocating int buffers such that afterwords we would be able to retrieve the width, height
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer c = stack.mallocInt(1);

            // Load the image from file using STBImage
            buffer = STBImage.stbi_load(fullFileName, w, h, c, 4);
            if (buffer == null)
                throw new Exception(String.format("Image File: %s not loaded. Reason: %s", filename, STBImage.stbi_failure_reason()));

            width = w.get();
            height = h.get();
        }

        // Create texture
        int textureID = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureID);

        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
        GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);

        // Set texture parameters (optional, but recommended)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR); // No mipmapping for MAG filter
        GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, -1f);

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);

        // Free the image buffer after uploading the texture data
        STBImage.stbi_image_free(buffer);

        return textureID;
    }


    private int createVAO() {
        int vao = GL30.glGenVertexArrays();
        vaos.add(vao);
        GL30.glBindVertexArray(vao);
        return vao;
    }

    private void storeIndicesBuffer(int[] indices)
    {
        // Creating the VBO of indices (IBO), and storing the indices in the buffer
        int vbo = GL15.glGenBuffers();
        vbos.add(vbo);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, vbo);
        IntBuffer buffer = Utils.storeDataInIntBuffer(indices);
        GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
    }

    private void storeDataInAttribList(int attribNo, int vertexCount, float[] data)
    {
        // Creating a new buffer and adding it to list of buffers
        int vbo = GL15.glGenBuffers();
        vbos.add(vbo);
        // Binding the buffer and storing the buffer data
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        FloatBuffer buf = Utils.storeDataInFloatBuffer(data);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buf, GL15.GL_STATIC_DRAW);

        // Linking between a new attribute and the currently bind buffer
        GL20.glVertexAttribPointer(attribNo, vertexCount, GL11.GL_FLOAT, false, 0, 0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0); // Unbinding buffer
    }

    private void unbind() {
        GL30.glBindVertexArray(0);
    }

    public void cleanup()
    {
        for (int vao: vaos)
            GL30.glDeleteVertexArrays(vao);
        for (int vbo: vbos)
            GL30.glDeleteBuffers(vbo);
        for (int texture: textures)
            GL11.glDeleteTextures(texture);
    }
}
