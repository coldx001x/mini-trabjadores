package mw;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;

public class WorkerModels {
  public static EntityModelLayer layer(String key) { return new EntityModelLayer(Mod.id(key), "main"); }

  public static TexturedModelData create(String key) {
    return switch (key) {
      case "minero" -> minero();
      case "granjero" -> granjero();
      case "lenador" -> lenador();
      case "minero_b" -> CubeModels.minero();
      case "granjero_b" -> CubeModels.granjero();
      case "lenador_b" -> CubeModels.lenador();
      default -> throw new IllegalArgumentException(key);
    };
  }

  private static TexturedModelData minero() {
    ModelData data = new ModelData();
    ModelPartData root = data.getRoot();
    root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
    ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(84, 0).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 8.0f, 5.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(32, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(-6.0f, 10.5f, 0.0f));
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(44, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(6.0f, 10.5f, 0.0f));
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(56, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(-2.5f, 17.0f, 0.0f));
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(72, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(2.5f, 17.0f, 0.0f));
    head.addChild("duro", ModelPartBuilder.create().uv(40, 0).cuboid(-5.5f, -11.0f, -5.5f, 11.0f, 4.0f, 11.0f), ModelTransform.NONE);
    body.addChild("chaleco", ModelPartBuilder.create().uv(0, 19).cuboid(-5.0f, 0.0f, -3.0f, 10.0f, 6.0f, 6.0f), ModelTransform.NONE);
    body.addChild("cinturon", ModelPartBuilder.create().uv(88, 19).cuboid(-5.0f, 6.0f, -3.0f, 10.0f, 2.0f, 6.0f), ModelTransform.NONE);
    head.addChild("oreja_d", ModelPartBuilder.create().uv(120, 19).cuboid(-6.0f, -7.0f, -1.0f, 1.0f, 3.0f, 3.0f), ModelTransform.NONE);
    head.addChild("oreja_i", ModelPartBuilder.create().uv(0, 31).cuboid(5.0f, -7.0f, -1.0f, 1.0f, 3.0f, 3.0f), ModelTransform.NONE);
    head.addChild("hocico", ModelPartBuilder.create().uv(8, 31).cuboid(-2.0f, -4.0f, -7.0f, 4.0f, 3.0f, 2.0f), ModelTransform.NONE);
    head.addChild("farol", ModelPartBuilder.create().uv(20, 31).cuboid(-1.5f, -11.5f, -6.5f, 3.0f, 3.0f, 1.0f), ModelTransform.NONE);
    return TexturedModelData.of(data, 128, 128);
  }

  private static TexturedModelData granjero() {
    ModelData data = new ModelData();
    ModelPartData root = data.getRoot();
    root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
    ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(84, 0).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 8.0f, 5.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(32, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(-6.0f, 10.5f, 0.0f));
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(44, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(6.0f, 10.5f, 0.0f));
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(56, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(-2.5f, 17.0f, 0.0f));
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(72, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(2.5f, 17.0f, 0.0f));
    head.addChild("duro", ModelPartBuilder.create().uv(40, 0).cuboid(-5.5f, -10.5f, -5.5f, 11.0f, 3.0f, 11.0f), ModelTransform.NONE);
    body.addChild("chaleco", ModelPartBuilder.create().uv(0, 19).cuboid(-5.0f, 0.0f, -3.0f, 10.0f, 6.0f, 6.0f), ModelTransform.NONE);
    head.addChild("oreja_d", ModelPartBuilder.create().uv(88, 19).cuboid(-4.0f, -17.0f, -1.0f, 3.0f, 8.0f, 1.0f), ModelTransform.NONE);
    head.addChild("oreja_i", ModelPartBuilder.create().uv(96, 19).cuboid(1.0f, -17.0f, -1.0f, 3.0f, 8.0f, 1.0f), ModelTransform.NONE);
    body.addChild("cinturon", ModelPartBuilder.create().uv(0, 31).cuboid(-5.0f, 6.0f, -3.0f, 10.0f, 2.0f, 6.0f), ModelTransform.NONE);
    body.addChild("cola", ModelPartBuilder.create().uv(32, 31).cuboid(-1.5f, 5.0f, 2.5f, 3.0f, 3.0f, 2.0f), ModelTransform.NONE);
    head.addChild("hocico", ModelPartBuilder.create().uv(42, 31).cuboid(-2.5f, -4.0f, -6.0f, 5.0f, 3.0f, 1.0f), ModelTransform.NONE);
    return TexturedModelData.of(data, 128, 128);
  }

  private static TexturedModelData lenador() {
    ModelData data = new ModelData();
    ModelPartData root = data.getRoot();
    root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
    ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(84, 0).cuboid(-4.5f, 0.0f, -2.5f, 9.0f, 8.0f, 5.0f),
        ModelTransform.pivot(0.0f, 9.0f, 0.0f));
    ModelPartData right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(32, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(-6.0f, 10.5f, 0.0f));
    ModelPartData left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(44, 19).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 8.0f, 3.0f),
        ModelTransform.pivot(6.0f, 10.5f, 0.0f));
    ModelPartData right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(56, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(-2.5f, 17.0f, 0.0f));
    ModelPartData left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(72, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 7.0f, 4.0f),
        ModelTransform.pivot(2.5f, 17.0f, 0.0f));
    head.addChild("duro", ModelPartBuilder.create().uv(40, 0).cuboid(-5.5f, -11.0f, -5.5f, 11.0f, 3.0f, 11.0f), ModelTransform.NONE);
    body.addChild("chaleco", ModelPartBuilder.create().uv(0, 19).cuboid(-5.0f, 0.0f, -3.0f, 10.0f, 6.0f, 6.0f), ModelTransform.NONE);
    body.addChild("cola", ModelPartBuilder.create().uv(88, 19).cuboid(-3.0f, 6.0f, 2.5f, 6.0f, 1.0f, 8.0f), ModelTransform.NONE);
    body.addChild("cinturon", ModelPartBuilder.create().uv(0, 31).cuboid(-5.0f, 6.0f, -3.0f, 10.0f, 2.0f, 6.0f), ModelTransform.NONE);
    head.addChild("hocico", ModelPartBuilder.create().uv(32, 31).cuboid(-3.0f, -4.0f, -6.5f, 6.0f, 3.0f, 2.0f), ModelTransform.NONE);
    head.addChild("oreja_d", ModelPartBuilder.create().uv(48, 31).cuboid(-5.5f, -10.0f, -2.0f, 2.0f, 2.0f, 2.0f), ModelTransform.NONE);
    head.addChild("oreja_i", ModelPartBuilder.create().uv(56, 31).cuboid(3.5f, -10.0f, -2.0f, 2.0f, 2.0f, 2.0f), ModelTransform.NONE);
    head.addChild("dientes", ModelPartBuilder.create().uv(64, 31).cuboid(-2.0f, -1.0f, -6.0f, 4.0f, 2.0f, 1.0f), ModelTransform.NONE);
    return TexturedModelData.of(data, 128, 128);
  }

}
