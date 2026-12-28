package mw;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.tag.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class WorkGoal extends Goal {
  private static final TagKey<Block> ORES = TagKey.of(RegistryKeys.BLOCK, Mod.id("ores"));
  private static final TagKey<Block> BUILDING = TagKey.of(RegistryKeys.BLOCK, Mod.id("building"));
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
      case "minero" -> state.isIn(worker.oresOnly() ? ORES : MINABLE) && safeToMine(pos);
      case "granjero" -> (state.getBlock() instanceof CropBlock crop && crop.isMature(state) && worker.hasSpace())
          || (state.isAir() && worker.getWorld().getBlockState(pos.down()).isOf(Blocks.FARMLAND)
              && seedSlot() >= 0);
      default -> state.isIn(BlockTags.LOGS) && !isProtected(pos) && naturalTree(pos);
    };
  }

  private boolean isProtected(BlockPos pos) {
    ServerWorld world = (ServerWorld) worker.getWorld();
    if (Placed.get(world).has(pos)) return true;
    // construcciones anteriores al mod: bloques de obra o con contenido a 2 bloques
    for (BlockPos p : BlockPos.iterate(pos.add(-2, -2, -2), pos.add(2, 2, 2))) {
      BlockState state = world.getBlockState(p);
      if (state.hasBlockEntity() || state.isIn(BUILDING)) return true;
    }
    return false;
  }

  private boolean safeToMine(BlockPos pos) {
    if (pos.equals(worker.getBlockPos().down()) || isProtected(pos)) return false;
    for (Direction dir : Direction.values())
      if (!worker.getWorld().getFluidState(pos.offset(dir)).isEmpty()) return false;
    return true;
  }

  private boolean naturalTree(BlockPos pos) {
    for (BlockPos p : BlockPos.iterate(pos.add(-2, 0, -2), pos.add(2, 7, 2))) {
      BlockState state = worker.getWorld().getBlockState(p);
      if (state.getBlock() instanceof LeavesBlock && !state.get(LeavesBlock.PERSISTENT)) return true;
    }
    return false;
  }

  private int seedSlot() {
    for (int i = 2; i < worker.inventory.size(); i++)
      if (worker.inventory.getStack(i).getItem() instanceof BlockItem item
          && item.getBlock() instanceof CropBlock) return i;
    return -1;
  }

  @Override public boolean canStart() {
    if (cooldown-- > 0 || worker.home == null) return false;
    cooldown = 20;
    double away = worker.getBlockPos().getSquaredDistance(worker.home);
    if (away > 400) { // perdido o atascado lejos: vuelve a su puesto
      worker.refreshPositionAndAngles(worker.home, worker.getYaw(), 0);
      return false;
    }
    if (worker.findTool().isEmpty()) return false;
    if (!worker.hasSpace() && !worker.job().equals("granjero")) return false;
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
    if (target == null) {
      unreachable.clear();
      cooldown = 40;
      if (away > 100) worker.getNavigation().startMovingTo(
          worker.home.getX() + 0.5, worker.home.getY(), worker.home.getZ() + 0.5, 1.0);
    }
    return target != null;
  }

  @Override public void start() { time = 0; progress = 0; }
  @Override public void stop() {
    worker.getNavigation().stop();
    endAnimation();
    target = null;
  }

  private void endAnimation() {
    worker.setWorking(false);
    if (target != null) worker.getWorld().setBlockBreakingInfo(worker.getId(), target, -1);
  }
  @Override public boolean shouldRunEveryTick() { return true; }
  @Override public boolean shouldContinue() { return target != null && time < 200 && valid(target); }

  @Override public void tick() {
    if (target == null) return;
    time++;
    double x = target.getX() + 0.5, z = target.getZ() + 0.5;
    worker.getLookControl().lookAt(x, target.getY() + 0.5, z);
    double dx = x - worker.getX(), dz = z - worker.getZ(), dy = target.getY() - worker.getY();
    if (dx * dx + dz * dz > 3.2 || dy > 6 || dy < -2) {
      worker.setWorking(false);
      if (time % 10 == 1) worker.getNavigation().startMovingTo(x, target.getY(), z, 1.0);
      if (time >= 199) unreachable.add(target);
      return;
    }
    worker.getNavigation().stop();
    worker.setWorking(true);
    BlockState state = worker.getWorld().getBlockState(target);
    if (progress % 6 == 0) {
      worker.swingHand(Hand.MAIN_HAND);
      worker.playSound(state.isAir() ? SoundEvents.ITEM_HOE_TILL
          : state.getSoundGroup().getHitSound(), 0.5f, 1f);
    }
    if (!state.isAir() && !worker.job().equals("granjero"))
      worker.getWorld().setBlockBreakingInfo(worker.getId(), target, Math.min(9, progress / 3));
    if (++progress >= 30) {
      harvest();
      endAnimation();
      target = null;
    }
  }

  private void harvest() {
    ServerWorld world = (ServerWorld) worker.getWorld();
    BlockState state = world.getBlockState(target);
    if (state.isAir()) {
      int slot = seedSlot();
      if (slot >= 0 && worker.inventory.getStack(slot).getItem() instanceof BlockItem item) {
        world.setBlockState(target, item.getBlock().getDefaultState());
        worker.inventory.getStack(slot).decrement(1);
        worker.inventory.markDirty();
      }
      return;
    }
    ItemStack tool = worker.findTool();
    List<ItemStack> drops = Block.getDroppedStacks(state, world, target, world.getBlockEntity(target), worker, tool);
    if (state.getBlock() instanceof CropBlock crop) world.setBlockState(target, crop.withAge(0));
    else world.breakBlock(target, false);
    for (ItemStack drop : drops) {
      ItemStack rest = worker.store(drop);
      if (!rest.isEmpty()) Block.dropStack(world, target, rest);
    }
  }
}
