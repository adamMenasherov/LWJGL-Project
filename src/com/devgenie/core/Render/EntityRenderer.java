package com.devgenie.core.Render;

import com.devgenie.ObjectUtils.ClipPlane;
import com.devgenie.core.Camera;
import com.devgenie.core.Entity.Entity;
import com.devgenie.core.Entity.Model;
import com.devgenie.core.Lighting.Light;
import com.devgenie.core.Shader.EntityShader;
import com.devgenie.core.WindowManager;
import com.devgenie.core.Utils.Maths;
import com.devgenie.tests.Launcher;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityRenderer extends Renderer3D<Entity> {

    private final WindowManager window;
    private static EntityRenderer instance;

    private final Map<Model, List<Entity>> renderMap;

    private EntityRenderer() throws Exception {
        this.window = Launcher.getWindow();
        this.renderMap = new HashMap<>();
        this.shader = new EntityShader();
        this.shader.GetUniformLocations();
    }

    public static EntityRenderer create() throws Exception {
        return new EntityRenderer();
    }

    public static EntityRenderer init() throws Exception {
        return instance == null ? instance = create() : instance;
    }

    public static EntityRenderer getInstance() {
        return instance;
    }

    @Override
    public void render(Camera camera) {
        shader.bind();
        shader.setUniformsBeforeRender(camera, lights, window, false, clipPlane, fog); // Setting the uniforms of the vertex shader.
        for (Model model : renderMap.keySet()) // Going over all the models.
        {
            // Uploading each specific model once, and rendering all the entities that use this model.
            prepareModel(model); // Preparing the model by binding the VAO and enabling attributes
            List<Entity> batch = renderMap.get(model); // Getting all the entities of this specific model
            for (Entity entity : batch) {
                prepareInstance(entity); // Setting the entity-related uniforms and then drawing
                GL11.glDrawElements(GL11.GL_TRIANGLES, entity.getModel().getVertexCount(), GL11.GL_UNSIGNED_INT, 0);
            }
            unbindModel(); // Unbinding the model
        }
        shader.unbind();
    }

    /**
     * Preparing the model for drawing by binding it's VAO and enabling the attributes.
     * The first attribute is the vertices, the second is the texture coordinates, and the third is the normals.
     *
     * @param model The model of which the VAO will bind.
     */
    private void prepareModel(Model model) {
        // Binding VAO
        GL30.glBindVertexArray(model.getId());
        // Enabling attributes
        GL20.glEnableVertexAttribArray(0);
        GL20.glEnableVertexAttribArray(1);
        GL20.glEnableVertexAttribArray(2);
        if (model.getTexture().isHasTransparency()) {
            // If transparency is on, we disable culling.
            MasterRenderer.disableCulling();
        }
        // Activating and binding texture.
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, model.getTexture().getId());
    }

    /**
     * Unbinding the model after it has been used in rendering.
     */
    private void unbindModel() {
        // Enabling culling back
        MasterRenderer.enableCulling();
        // Disabling all attributes and unbinding VAO
        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL20.glDisableVertexAttribArray(2);
        GL30.glBindVertexArray(0);
    }

    /**
     * A function that sets the entity-related uniforms before rendering.
     *
     * @param entity The entity of which the uniforms are going to be set upon.
     */
    private void prepareInstance(Entity entity) {
        // Setting the transformation matrix by creating one with respect to the entity's scale, transform and position
        shader.setUniform("transformationMatrix", Maths.createTransformationMatrix(entity));
        shader.setUniform("shineDamper", entity.getModel().getTexture().getShineDamper());
        shader.setUniform("reflectivity", entity.getModel().getTexture().getReflectivity());
        shader.setUniform("useFakeLighting", entity.getModel().getTexture().isUseFakeLighting());
    }


    public void process(Entity entity) {
        super.process(entity);
        Model model = entity.getModel();
        List<Entity> batch = renderMap.get(model);
        if (batch != null) // There are entities who use this model
        {
            batch.add(entity);
        } else { // There are no entities who use this model
            List<Entity> newBatch = new ArrayList<>();
            newBatch.add(entity);
            renderMap.put(model, newBatch);

        }
    }

    @Override
    public void finish() {
        super.finish();
        renderMap.clear();
    }
}