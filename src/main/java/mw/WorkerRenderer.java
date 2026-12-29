package mw;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WorkerRenderer extends BipedEntityRenderer<WorkerEntity, BipedEntityModel<WorkerEntity>> {
  private final BipedEntityModel<WorkerEntity> classic, cubes;

  public WorkerRenderer(EntityRendererFactory.Context ctx, String job) {
    super(ctx, new WorkerModel(ctx.getPart(WorkerModels.layer(job + "_b")), true), 0.25f);
    cubes = model;
    classic = new WorkerModel(ctx.getPart(WorkerModels.layer(job)), false);
  }

  @Override public void render(WorkerEntity entity, float yaw, float tickDelta, MatrixStack matrices,
      VertexConsumerProvider vertices, int light) {
    model = entity.classicSkin() ? classic : cubes;
    super.render(entity, yaw, tickDelta, matrices, vertices, light);
  }

  @Override protected void scale(WorkerEntity entity, MatrixStack matrices, float amount) {
    matrices.scale(0.65f, 0.65f, 0.65f);
  }

  @Override public Identifier getTexture(WorkerEntity entity) {
    return Mod.id("textures/entity/" + entity.job() + (entity.classicSkin() ? "" : "_b") + ".png");
  }
}
