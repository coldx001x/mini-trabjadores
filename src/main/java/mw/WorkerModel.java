package mw;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

public class WorkerModel extends BipedEntityModel<WorkerEntity> {
  public WorkerModel(ModelPart root) { super(root); }

  @Override public void setArmAngle(Arm arm, MatrixStack matrices) {
    super.setArmAngle(arm, matrices);
    matrices.translate(0f, -0.25f, 0f); // brazos cortos: sube la herramienta a la mano
  }

  @Override public void setAngles(WorkerEntity e, float limbAngle, float limbDistance,
      float age, float headYaw, float headPitch) {
    super.setAngles(e, limbAngle, limbDistance, age, headYaw, headPitch);
    // cuerpo compacto: recoloca las articulaciones
    boolean miner = e.job().equals("minero");
    head.pivotY = miner ? 11f : 9f;
    body.pivotY = miner ? 11f : 9f;
    rightArm.setPivot(miner ? -5.25f : -6f, miner ? 12f : 10.5f, 0f);
    leftArm.setPivot(miner ? 5.25f : 6f, miner ? 12f : 10.5f, 0f);
    rightLeg.setPivot(miner ? -2f : -2.5f, miner ? 17.5f : 17f, 0f);
    leftLeg.setPivot(miner ? 2f : 2.5f, miner ? 17.5f : 17f, 0f);
    if (!e.isWorking()) return;
    float s = MathHelper.sin(age * 0.6f);
    switch (e.job()) {
      case "minero" -> { // golpe de arriba hacia abajo
        rightArm.pitch = -1.8f + s;
        leftArm.pitch = -1.0f + s * 0.5f;
      }
      case "lenador" -> { // hachazo de lado
        rightArm.pitch = -1.4f;
        leftArm.pitch = -1.2f;
        rightArm.yaw = s * 0.9f;
        leftArm.yaw = s * 0.9f;
        body.yaw = s * 0.3f;
      }
      default -> { // se inclina hacia la tierra
        head.pitch = 0.6f;
        rightArm.pitch = -0.8f + s * 0.5f;
        leftArm.pitch = -0.8f - s * 0.5f;
      }
    }
    hat.copyTransform(head);
  }
}
