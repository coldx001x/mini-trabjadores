package mw;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.*;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;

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
      if (ctx.getPlayer() != null) worker.dir = ctx.getPlayer().getHorizontalFacing();
      NbtComponent data = ctx.getStack().get(DataComponentTypes.CUSTOM_DATA);
      if (data != null) {
        worker.unpack(data.copyNbt());
        ctx.getStack().decrement(1); // también en creativo, para no duplicar
      } else ctx.getStack().decrementUnlessCreative(1, ctx.getPlayer());
    }
    return ActionResult.success(ctx.getWorld().isClient);
  }

  @Override public void appendTooltip(ItemStack stack, Item.TooltipContext context,
      List<Text> tooltip, TooltipType tooltipType) {
    if (stack.contains(DataComponentTypes.CUSTOM_DATA))
      tooltip.add(Text.literal("Guarda su inventario y su vida").formatted(Formatting.GRAY));
  }
}
