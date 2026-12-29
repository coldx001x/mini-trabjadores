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
    ModelPartData head = root.addChild("head", ModelPartBuilder.create(), ModelTransform.pivot(0f, 11f, 0f));
    head.addChild("c0", ModelPartBuilder.create().uv(128, 32).cuboid(-4.5f, -7.0f, -3.5f, 9.0f, 7.0f, 7.0f), ModelTransform.NONE);
    head.addChild("c1", ModelPartBuilder.create().uv(192, 32).cuboid(4.4f, -4.0f, -1.0f, 0.8f, 2.0f, 2.0f), ModelTransform.NONE);
    head.addChild("c2", ModelPartBuilder.create().uv(192, 32).cuboid(-5.2f, -4.0f, -1.0f, 0.8f, 2.0f, 2.0f), ModelTransform.NONE);
    head.addChild("c3", ModelPartBuilder.create().uv(0, 64).cuboid(-0.8f, -4.0f, -4.3f, 1.6f, 2.0f, 0.9f), ModelTransform.NONE);
    head.addChild("c4", ModelPartBuilder.create().uv(64, 64).cuboid(1.7f, -5.0f, -3.65f, 1.0f, 1.0f, 0.25f), ModelTransform.NONE);
    head.addChild("c5", ModelPartBuilder.create().uv(64, 64).cuboid(-2.7f, -5.0f, -3.65f, 1.0f, 1.0f, 0.25f), ModelTransform.NONE);
    head.addChild("c6", ModelPartBuilder.create().uv(128, 64).cuboid(2.1f, -5.0f, -3.8f, 0.4f, 0.4f, 0.2f), ModelTransform.NONE);
    head.addChild("c7", ModelPartBuilder.create().uv(128, 64).cuboid(-2.3f, -5.0f, -3.8f, 0.4f, 0.4f, 0.2f), ModelTransform.NONE);
    head.addChild("c8", ModelPartBuilder.create().uv(192, 64).cuboid(-3.0f, -5.5f, -3.8f, 6.0f, 0.5f, 0.3f), ModelTransform.NONE);
    head.addChild("c9", ModelPartBuilder.create().uv(0, 96).cuboid(-4.0f, -3.0f, -4.0f, 8.0f, 2.8f, 0.7f), ModelTransform.NONE);
    head.addChild("c10", ModelPartBuilder.create().uv(64, 96).cuboid(1.2f, -1.5f, -3.8f, 2.8f, 2.5f, 0.6f), ModelTransform.NONE);
    head.addChild("c11", ModelPartBuilder.create().uv(64, 96).cuboid(-4.0f, -1.5f, -3.8f, 2.8f, 2.5f, 0.6f), ModelTransform.NONE);
    head.addChild("c12", ModelPartBuilder.create().uv(0, 96).cuboid(-2.2f, -0.0f, -3.7f, 4.4f, 2.0f, 0.6f), ModelTransform.NONE);
    head.addChild("c13", ModelPartBuilder.create().uv(64, 96).cuboid(0.2f, -3.0f, -4.3f, 3.3f, 1.0f, 0.6f), ModelTransform.NONE);
    head.addChild("c14", ModelPartBuilder.create().uv(64, 96).cuboid(-3.5f, -3.0f, -4.3f, 3.3f, 1.0f, 0.6f), ModelTransform.NONE);
    head.addChild("c15", ModelPartBuilder.create().uv(128, 96).cuboid(-5.0f, -9.0f, -4.0f, 10.0f, 2.5f, 8.0f), ModelTransform.NONE);
    head.addChild("c16", ModelPartBuilder.create().uv(192, 0).cuboid(-5.5f, -7.2f, -4.5f, 11.0f, 1.0f, 9.0f), ModelTransform.NONE);
    head.addChild("c17", ModelPartBuilder.create().uv(192, 96).cuboid(-6.0f, -7.0f, -5.0f, 12.0f, 1.0f, 2.5f), ModelTransform.NONE);
    head.addChild("c18", ModelPartBuilder.create().uv(192, 0).cuboid(-5.1f, -7.8f, -4.1f, 10.2f, 0.8f, 0.3f), ModelTransform.NONE);
    head.addChild("c19", ModelPartBuilder.create().uv(0, 128).cuboid(-1.5f, -9.5f, -5.4f, 3.0f, 2.3f, 0.9f), ModelTransform.NONE);
    head.addChild("c20", ModelPartBuilder.create().uv(64, 128).cuboid(-1.0f, -9.0f, -5.8f, 2.0f, 1.3f, 0.5f), ModelTransform.NONE);
    head.addChild("c21", ModelPartBuilder.create().uv(128, 128).cuboid(-0.5f, -8.7f, -5.9f, 1.0f, 0.7f, 0.2f), ModelTransform.NONE);
    ModelPartData body = root.addChild("body", ModelPartBuilder.create(), ModelTransform.pivot(0f, 11f, 0f));
    body.addChild("c0", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, -0.0f, -3.0f, 8.0f, 7.0f, 6.0f), ModelTransform.NONE);
    body.addChild("c1", ModelPartBuilder.create().uv(64, 0).cuboid(-3.0f, -0.0f, -3.3f, 6.0f, 4.0f, 6.6f), ModelTransform.NONE);
    body.addChild("c2", ModelPartBuilder.create().uv(128, 0).cuboid(2.0f, 1.0f, -3.6f, 1.0f, 4.0f, 0.3f), ModelTransform.NONE);
    body.addChild("c3", ModelPartBuilder.create().uv(128, 0).cuboid(-3.0f, 1.0f, -3.6f, 1.0f, 4.0f, 0.3f), ModelTransform.NONE);
    body.addChild("c4", ModelPartBuilder.create().uv(192, 0).cuboid(-1.0f, 5.0f, -3.7f, 2.0f, 1.0f, 0.3f), ModelTransform.NONE);
    body.addChild("c5", ModelPartBuilder.create().uv(128, 0).cuboid(-4.0f, 6.0f, -3.5f, 8.0f, 1.0f, 0.4f), ModelTransform.NONE);
    body.addChild("c6", ModelPartBuilder.create().uv(0, 32).cuboid(-3.0f, 3.0f, -3.8f, 2.0f, 2.0f, 0.4f), ModelTransform.NONE);
    body.addChild("c7", ModelPartBuilder.create().uv(64, 32).cuboid(-0.0f, 1.0f, -3.7f, 1.0f, 1.0f, 0.3f), ModelTransform.NONE);
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.pivot(-5.25f, 12f, 0f));
    right_arm.addChild("c0", ModelPartBuilder.create().uv(64, 0).cuboid(-1.25f, -0.0f, -2.5f, 2.5f, 4.0f, 5.0f), ModelTransform.NONE);
    right_arm.addChild("c1", ModelPartBuilder.create().uv(128, 0).cuboid(-1.15f, 3.5f, -2.3f, 2.2f, 2.0f, 4.6f), ModelTransform.NONE);
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.pivot(5.25f, 12f, 0f));
    left_arm.addChild("c0", ModelPartBuilder.create().uv(64, 0).cuboid(-1.25f, -0.0f, -2.5f, 2.5f, 4.0f, 5.0f), ModelTransform.NONE);
    left_arm.addChild("c1", ModelPartBuilder.create().uv(128, 0).cuboid(-1.05f, 3.5f, -2.3f, 2.2f, 2.0f, 4.6f), ModelTransform.NONE);
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-2f, 17.5f, 0f));
    right_leg.addChild("c0", ModelPartBuilder.create().uv(192, 128).cuboid(-1.5f, -0.0f, -2.5f, 3.0f, 4.5f, 5.0f), ModelTransform.NONE);
    right_leg.addChild("c1", ModelPartBuilder.create().uv(0, 160).cuboid(-2.0f, 4.0f, -3.0f, 4.0f, 2.5f, 6.0f), ModelTransform.NONE);
    right_leg.addChild("c2", ModelPartBuilder.create().uv(64, 160).cuboid(-2.1f, 5.9f, -3.1f, 4.2f, 0.6f, 6.2f), ModelTransform.NONE);
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(2f, 17.5f, 0f));
    left_leg.addChild("c0", ModelPartBuilder.create().uv(192, 128).cuboid(-1.5f, -0.0f, -2.5f, 3.0f, 4.5f, 5.0f), ModelTransform.NONE);
    left_leg.addChild("c1", ModelPartBuilder.create().uv(0, 160).cuboid(-2.0f, 4.0f, -3.0f, 4.0f, 2.5f, 6.0f), ModelTransform.NONE);
    left_leg.addChild("c2", ModelPartBuilder.create().uv(64, 160).cuboid(-2.1f, 5.9f, -3.1f, 4.2f, 0.6f, 6.2f), ModelTransform.NONE);
    return TexturedModelData.of(data, 256, 256);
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
