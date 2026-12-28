package mw;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;

public class WorkerModels {
  public static EntityModelLayer layer(String job) { return new EntityModelLayer(Mod.id(job), "main"); }

  public static TexturedModelData create(String job) {
    return switch (job) {
      case "minero" -> minero();
      case "granjero" -> granjero();
      default -> lenador();
    };
  }

  public static TexturedModelData minero() {
    ModelData data = new ModelData();
    ModelPartData root = data.getRoot();
    root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
    ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(84, 0).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 8.0f, 5.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(112, 0).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(-6.0f, 10.5f, 0.0f));
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(0, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(6.0f, 10.5f, 0.0f));
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(12, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(-2.5f, 17.0f, 0.0f));
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(28, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(2.5f, 17.0f, 0.0f));
    head.addChild("casco", ModelPartBuilder.create().uv(40, 0).cuboid(-5.5f, -11.0f, -5.5f, 11.0f, 4.0f, 11.0f), ModelTransform.NONE);
    body.addChild("mochila", ModelPartBuilder.create().uv(44, 19).cuboid(-4.0f, 0.0f, 2.5f, 8.0f, 7.0f, 4.0f), ModelTransform.NONE);
    head.addChild("farol", ModelPartBuilder.create().uv(68, 19).cuboid(-1.5f, -11.0f, -7.0f, 3.0f, 3.0f, 2.0f), ModelTransform.NONE);
    body.addChild("saco", ModelPartBuilder.create().uv(78, 19).cuboid(-3.0f, -2.0f, 3.0f, 6.0f, 2.0f, 3.0f), ModelTransform.NONE);
    head.addChild("visera", ModelPartBuilder.create().uv(96, 19).cuboid(-5.5f, -7.5f, -7.0f, 11.0f, 1.0f, 2.0f), ModelTransform.NONE);
    return TexturedModelData.of(data, 128, 128);
  }

  public static TexturedModelData granjero() {
    ModelData data = new ModelData();
    ModelPartData root = data.getRoot();
    root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
    ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(40, 19).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 8.0f, 5.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(96, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(-6.0f, 10.5f, 0.0f));
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(108, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(6.0f, 10.5f, 0.0f));
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(0, 33).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(-2.5f, 17.0f, 0.0f));
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(16, 33).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(2.5f, 17.0f, 0.0f));
    head.addChild("ala", ModelPartBuilder.create().uv(40, 0).cuboid(-8.0f, -8.5f, -8.0f, 16.0f, 1.0f, 16.0f), ModelTransform.NONE);
    head.addChild("copa", ModelPartBuilder.create().uv(0, 19).cuboid(-5.0f, -12.0f, -5.0f, 10.0f, 4.0f, 10.0f), ModelTransform.NONE);
    body.addChild("cesta", ModelPartBuilder.create().uv(68, 19).cuboid(-4.5f, -1.0f, 2.5f, 9.0f, 8.0f, 5.0f), ModelTransform.NONE);
    body.addChild("delantal", ModelPartBuilder.create().uv(32, 33).cuboid(-3.5f, 2.0f, -3.5f, 7.0f, 7.0f, 1.0f), ModelTransform.NONE);
    body.addChild("cosecha", ModelPartBuilder.create().uv(48, 33).cuboid(-3.5f, -3.0f, 3.5f, 7.0f, 2.0f, 3.0f), ModelTransform.NONE);
    return TexturedModelData.of(data, 128, 128);
  }

  public static TexturedModelData lenador() {
    ModelData data = new ModelData();
    ModelPartData root = data.getRoot();
    root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
    ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(84, 0).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 8.0f, 5.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(112, 0).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(-6.0f, 10.5f, 0.0f));
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(0, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(6.0f, 10.5f, 0.0f));
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(12, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(-2.5f, 17.0f, 0.0f));
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(28, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(2.5f, 17.0f, 0.0f));
    head.addChild("gorro", ModelPartBuilder.create().uv(40, 0).cuboid(-5.5f, -11.5f, -5.5f, 11.0f, 4.0f, 11.0f), ModelTransform.NONE);
    body.addChild("mochila", ModelPartBuilder.create().uv(44, 19).cuboid(-3.5f, 2.0f, 2.5f, 7.0f, 5.0f, 3.0f), ModelTransform.NONE);
    head.addChild("barba", ModelPartBuilder.create().uv(64, 19).cuboid(-4.0f, -3.0f, -6.5f, 8.0f, 5.0f, 2.0f), ModelTransform.NONE);
    body.addChild("tronco", ModelPartBuilder.create().uv(84, 19).cuboid(-6.0f, -1.0f, 2.5f, 12.0f, 3.0f, 3.0f), ModelTransform.NONE);
    head.addChild("pompon", ModelPartBuilder.create().uv(114, 19).cuboid(-1.5f, -13.5f, -1.5f, 3.0f, 2.0f, 3.0f), ModelTransform.NONE);
    return TexturedModelData.of(data, 128, 128);
  }

}
