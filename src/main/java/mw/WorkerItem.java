package mw;

import net.minecraft.entity.*;
import net.minecraft.item.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

public class WorkerItem extends Item {
  private final EntityType<WorkerEntity> type;

  public WorkerItem(EntityType<WorkerEntity> type) {
    super(new Item.Settings().maxCount(16));
    this.type = type;
  }

  @Override public ActionResult useOnBlock(ItemUsageContext ctx) {
    if (ctx.getWorld() instanceof ServerWorld world) {
      WorkerEntity worker = type.spawn(world, ctx.getBlockPos().offset(ctx.getSide()), SpawnReason.SPAWN_EGG);
      if (worker == null) return ActionResult.FAIL;
      worker.home = worker.getBlockPos();
      ctx.getStack().decrementUnlessCreative(1, ctx.getPlayer());
    }
    return ActionResult.success(ctx.getWorld().isClient);
  }
}
