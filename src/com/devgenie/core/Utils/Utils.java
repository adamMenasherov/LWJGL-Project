package com.devgenie.core.Utils;

import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Utils {
    public static FloatBuffer storeDataInFloatBuffer(float[] data) {
        FloatBuffer buffer = MemoryUtil.memAllocFloat(data.length);
        buffer.put(data).flip();

        return buffer;
    }

    public static IntBuffer storeDataInIntBuffer(int[] data) {
        IntBuffer buffer = MemoryUtil.memAllocInt(data.length);
        buffer.put(data).flip();

        return buffer;
    }

    public static String loadResource(String filename) throws Exception {
        String result = "";
        try (InputStream in = Utils.class.getResourceAsStream(filename); Scanner scanner = new Scanner(in, StandardCharsets.UTF_8.name())) {
            result = scanner.useDelimiter("\\A").next();
        } catch (Exception e) {
            System.err.println("Exception in reading file");
        }
        return result;
    }

    public static List<String> readFileLines(String resourcePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (InputStream inputStream = Utils.class.getClassLoader().getResourceAsStream(resourcePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            if (inputStream == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            throw new RuntimeException("Resource not found: " + resourcePath);
        }
        return lines;
    }

    public static void printMatrix(Matrix4f matrix) {
        System.out.println(matrix);
    }
}
