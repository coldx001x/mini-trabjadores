package mw;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public class WorkGoal extends Goal {
  private static final TagKey<Block> MINABLE = TagKey.of(RegistryKeys.BLOCK, Mod.id("minable"));
  private final WorkerEntity worker;
  private final Set<BlockPos> unreachable = new HashSet<>();
  private BlockPos target;
  private int time, progress, cooldown;

  public WorkGoal(WorkerEntity worker) {
    this.worker = worker;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  private boolean valid(BlockPos pos) {
    BlockState state = worker.getWorld().getBlockState(pos);
    return switch (worker.job()) {
      case "minero" -> state.isIn(MINABLE);
      case "granjero" -> state.getBlock() instanceof CropBlock crop && crop.isMature(state);
      default -> state.isIn(BlockTags.LOGS);
    };
  }

  @Override public boolean canStart() {
    if (cooldown-- > 0 || worker.home == null) return false;
    cooldown = 20;
    if (worker.findTool().isEmpty() || !worker.hasSpace()) return false;
    int up = worker.job().equals("lenador") ? 6 : 1;
    int down = worker.job().equals("minero") ? 2 : 0;
    target = null;
    double best = Double.MAX_VALUE;
    for (BlockPos pos : BlockPos.iterate(worker.home.add(-8, -down, -8), worker.home.add(8, up, 8))) {
      double d = pos.getSquaredDistance(worker.getBlockPos());
      if (d < best && !unreachable.contains(pos) && valid(pos)) {
        best = d;
        target = pos.toImmutable();
      }
    }
    if (target == null) unreachable.clear();
    return target != null;
  }

  @Override public void start() { time = 0; progress = 0; }
  @Override public void stop() { worker.getNavigation().stop(); target = null; }
  @Override public boolean shouldRunEveryTick() { return true; }
  @Override public boolean shouldContinue() { return target != null && time < 200 && valid(target); }

  @Override public void tick() {
    time++;
    double x = target.getX() + 0.5, z = target.getZ() + 0.5;
    worker.getLookControl().lookAt(x, target.getY() + 0.5, z);
    double dx = x - worker.getX(), dz = z - worker.getZ(), dy = target.getY() - worker.getY();
    if (dx * dx + dz * dz > 3.2 || dy > 6 || dy < -2) {
      if (time % 10 == 1) worker.getNavigation().startMovingTo(x, target.getY(), z, 1.0);
      if (time >= 199) unreachable.add(target);
      return;
    }
    worker.getNavigation().stop();
    if (progress % 6 == 0) worker.swingHand(Hand.MAIN_HAND);
    if (++progress >= 30) {
      harvest();
      target = null;
    }
  }

  private void harvest() {
    ServerWorld world = (ServerWorld) worker.getWorld();
    BlockState state = world.getBlockState(target);
    ItemStack tool = worker.findTool();
    List<ItemStack> drops = Block.getDroppedStacks(state, world, target, world.getBlockEntity(target), worker, tool);
    if (state.getBlock() instanceof CropBlock crop) world.setBlockState(target, crop.withAge(0));
    else world.breakBlock(target, false);
    for (ItemStack drop : drops) {
      ItemStack rest = worker.inventory.addStack(drop);
      if (!rest.isEmpty()) Block.dropStack(world, target, rest);
    }
  }
}
