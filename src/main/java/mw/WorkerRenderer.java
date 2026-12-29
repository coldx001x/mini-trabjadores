package mw;

import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WorkerRenderer extends BipedEntityRenderer<WorkerEntity, BipedEntityModel<WorkerEntity>> {
  public WorkerRenderer(EntityRendererFactory.Context ctx, String job) {
    super(ctx, new WorkerModel(ctx.getPart(WorkerModels.layer(job))), 0.25f);
  }

  @Override protected void scale(WorkerEntity entity, MatrixStack matrices, float amount) {
    float s = entity.job().equals("minero") ? 0.7f : 0.65f;
    matrices.scale(s, s, s);
  }

  @Override public Identifier getTexture(WorkerEntity entity) {
    return Mod.id("textures/entity/" + entity.job() + ".png");
  }
}
