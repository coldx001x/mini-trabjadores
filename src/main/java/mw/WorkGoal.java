package mw;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.item.*;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class WorkGoal extends Goal {
  private static final TagKey<Block> STONE = TagKey.of(RegistryKeys.BLOCK, Mod.id("minable"));
  private static final TagKey<Block> SOFT = TagKey.of(RegistryKeys.BLOCK, Mod.id("soft"));
  private static final TagKey<Block> BUILDING = TagKey.of(RegistryKeys.BLOCK, Mod.id("building"));
  private final WorkerEntity worker;
  private final Set<BlockPos> unreachable = new HashSet<>();
  private BlockPos target, digging, travel;
  private int time, progress, cooldown, stuck;
  private Vec3d last = Vec3d.ZERO;

  public WorkGoal(WorkerEntity worker) {
    this.worker = worker;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  private BlockState at(BlockPos pos) { return worker.getWorld().getBlockState(pos); }

  private ItemStack toolFor(BlockState state) {
    if (worker.job().equals("minero") && state.isIn(BlockTags.SHOVEL_MINEABLE)) return worker.findShovel();
    ItemStack tool = worker.findTool();
    if (state.isToolRequired() && !tool.isSuitableFor(state)) return ItemStack.EMPTY;
    return tool;
  }

  private boolean valid(BlockPos pos) {
    if (!worker.inArea(pos)) return false;
    BlockState state = at(pos);
    return switch (worker.job()) {
      case "minero" -> {
        if (worker.mode() == 2) yield !state.isAir() && canTunnel(pos);
        int ore = Filters.find(Filters.ORES, state);
        boolean wanted = ore >= 0 ? worker.allows(ore)
            : worker.mode() == 1 && (state.isIn(STONE) || state.isIn(SOFT));
        yield wanted && !toolFor(state).isEmpty() && safeToMine(pos);
      }
      case "granjero" -> {
        if (worker.findTool().isEmpty()) yield false;
        if (state.getBlock() instanceof CropBlock crop) {
          int i = Filters.find(Filters.CROPS, state);
          if (i >= 0 && !worker.allows(i)) yield false;
          yield crop.isMature(state) || (worker.mode() == 0 && hasBoneMeal());
        }
        yield worker.mode() == 0 && state.isAir() && at(pos.down()).isOf(Blocks.FARMLAND)
            && seedSlot(null) >= 0;
      }
      default -> {
        int wood = Filters.find(Filters.WOODS, state);
        yield wood >= 0 && worker.allows(wood) && !worker.findTool().isEmpty()
            && !isProtected(pos) && naturalTree(pos);
      }
    };
  }

  private boolean isProtected(BlockPos pos) {
    if (worker.flag(WorkerEntity.F_NO_PROTECT)) return at(pos).hasBlockEntity();
    ServerWorld world = (ServerWorld) worker.getWorld();
    if (Placed.get(world).has(pos)) return true;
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

  /** Bloque que se puede quitar para abrirse paso hasta un mineral. */
  private boolean canTunnel(BlockPos pos) {
    BlockState state = at(pos);
    int ore = Filters.find(Filters.ORES, state);
    boolean ok = ore >= 0 ? worker.allows(ore) : state.isIn(STONE) || state.isIn(SOFT);
    return ok && !toolFor(state).isEmpty() && safeToMine(pos);
  }

  private boolean naturalTree(BlockPos pos) {
    for (BlockPos p : BlockPos.iterate(pos.add(-2, 0, -2), pos.add(2, 7, 2))) {
      BlockState state = at(p);
      if (state.getBlock() instanceof LeavesBlock && !state.get(LeavesBlock.PERSISTENT)) return true;
    }
    return false;
  }

  private int seedSlot(Block crop) {
    for (int i : worker.storageSlots())
      if (worker.inventory.getStack(i).getItem() instanceof BlockItem item
          && item.getBlock() instanceof CropBlock && (crop == null || item.getBlock() == crop)) {
        int f = Filters.find(Filters.CROPS, item.getBlock().getDefaultState());
        if (f < 0 || worker.allows(f)) return i;
      }
    return -1;
  }

  /** Rellena la ranura de polvo de hueso con lo que haya en el almacén. */
  private boolean hasBoneMeal() {
    if (worker.inventory.getStack(30).isOf(Items.BONE_MEAL)) return true;
    if (!worker.inventory.getStack(30).isEmpty()) return false;
    for (int i : worker.storageSlots())
      if (worker.inventory.getStack(i).isOf(Items.BONE_MEAL)) {
        worker.inventory.setStack(30, worker.inventory.removeStack(i));
        return true;
      }
    return false;
  }

  private BlockPos nextTunnel() {
    for (int i = 1; i <= worker.radius(); i++)
      for (int h = 1; h >= 0; h--) {
        BlockPos p = worker.home.offset(worker.dir, i).up(h);
        if (!at(p).getCollisionShape(worker.getWorld(), p).isEmpty()) return canTunnel(p) ? p : null;
      }
    return null;
  }

  private boolean exposed(BlockPos pos) {
    for (Direction d : Direction.values()) {
      BlockPos n = pos.offset(d);
      if (at(n).getCollisionShape(worker.getWorld(), n).isEmpty()) return true;
    }
    return false;
  }

  /** Menor puntuación = se hace antes. El minero va por capas, de arriba abajo. */
  private double score(BlockPos pos) {
    double d = worker.getEyePos().distanceTo(Vec3d.ofCenter(pos));
    if (worker.job().equals("minero")) {
      int top = worker.area()[4];
      d += (top - pos.getY()) * 1000;
      if (!exposed(pos)) d += 500;
    } else if (worker.job().equals("granjero")) {
      if (!(at(pos).getBlock() instanceof CropBlock c && c.isMature(at(pos)))) d += 1000;
    } else d += pos.getY() * 4; // el leñador empieza por abajo y termina el tronco
    return d;
  }

  private BlockPos search() {
    if (worker.job().equals("minero") && worker.mode() == 2) return nextTunnel();
    int[] a = worker.area();
    BlockPos found = null;
    double best = Double.MAX_VALUE;
    for (BlockPos pos : BlockPos.iterate(a[0], a[1], a[2], a[3], a[4], a[5])) {
      if (at(pos).isAir() && !worker.job().equals("granjero")) continue;
      double d = score(pos);
      if (d < best && !unreachable.contains(pos) && valid(pos)) {
        best = d;
        found = pos.toImmutable();
      }
    }
    return found;
  }

  private boolean standable(BlockPos p) {
    World world = worker.getWorld();
    return at(p).getCollisionShape(world, p).isEmpty() && world.getFluidState(p).isEmpty()
        && !at(p.down()).getCollisionShape(world, p.down()).isEmpty();
  }

  /** Sitio libre y firme junto al objetivo, para caminar o trepar hasta él. */
  private BlockPos spotNear(BlockPos goal) {
    BlockPos best = null;
    double dist = Double.MAX_VALUE;
    for (BlockPos p : BlockPos.iterate(goal.add(-2, -2, -2), goal.add(2, 2, 2))) {
      double d = p.getSquaredDistance(goal);
      if (d < dist && !p.equals(goal) && standable(p)) {
        dist = d;
        best = p.toImmutable();
      }
    }
    return best;
  }

  private void hopTo(BlockPos p) {
    worker.getNavigation().stop();
    worker.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, worker.getYaw(), 0);
    worker.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.3f, 0.7f);
  }

  private void wander() {
    int[] a = worker.area();
    var random = worker.getRandom();
    BlockPos from = worker.getBlockPos().add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
    if (from.getX() >= a[0] && from.getX() <= a[3] && from.getZ() >= a[2] && from.getZ() <= a[5]
        && standable(from))
      worker.getNavigation().startMovingTo(from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0.8);
  }

  @Override public boolean canStart() {
    if (worker.command == 0 && cooldown-- > 0) return false;
    if (worker.home == null) return false;
    cooldown = 20;
    target = travel = null;
    if (worker.command == 1 && worker.chest != null) travel = worker.chest;
    else if (worker.command != 0) travel = worker.home;
    if (travel != null) return true;
    if (worker.flag(WorkerEntity.F_PAUSED)) {
      worker.setStatus(WorkerEntity.PAUSED);
      return false;
    }
    if (worker.findTool().isEmpty() && worker.findShovel().isEmpty()) {
      worker.setStatus(WorkerEntity.NO_TOOL);
      return false;
    }
    if (!worker.hasSpace()) {
      worker.setStatus(WorkerEntity.FULL);
      if (worker.chest != null && !worker.flag(WorkerEntity.F_NO_AUTO)) travel = worker.chest;
      else if (worker.getBlockPos().getSquaredDistance(worker.home) > 4) travel = worker.home;
      return travel != null;
    }
    target = search();
    if (target == null) {
      unreachable.clear();
      cooldown = 40;
      worker.setStatus(WorkerEntity.IDLE);
      if (worker.inArea(worker.getBlockPos()) && worker.getRandom().nextInt(2) == 0) wander();
      if (!worker.inArea(worker.getBlockPos())) travel = worker.home;
      return travel != null;
    }
    worker.setStatus(WorkerEntity.WORK);
    return true;
  }

  @Override public void start() { time = 0; progress = 0; stuck = 0; digging = null; last = worker.getPos(); }

  @Override public void stop() {
    worker.getNavigation().stop();
    endAnimation();
    target = travel = null;
  }

  private void endAnimation() {
    worker.setWorking(false);
    worker.held = ItemStack.EMPTY;
    if (digging != null) worker.getWorld().setBlockBreakingInfo(worker.getId(), digging, -1);
    digging = null;
  }

  @Override public boolean shouldRunEveryTick() { return true; }
  @Override public boolean shouldContinue() {
    if (travel != null) return time < 300;
    return worker.command == 0 && !worker.flag(WorkerEntity.F_PAUSED)
        && target != null && time < 200 && valid(target);
  }

  /** Devuelve el bloque que toca romper ahora, o null si todavía debe acercarse. */
  private BlockPos reachable() {
    Vec3d eye = worker.getEyePos(), goal = Vec3d.ofCenter(target);
    if (worker.job().equals("minero")) {
      BlockHitResult hit = worker.getWorld().raycast(new RaycastContext(eye, goal,
          RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, worker));
      boolean miss = hit.getType() == HitResult.Type.MISS;
      BlockPos first = miss ? target : hit.getBlockPos();
      if (eye.distanceTo(miss ? goal : hit.getPos()) > 4.5) return null;
      if (first.equals(target) || canTunnel(first)) return first;
      return null;
    }
    double dx = goal.x - worker.getX(), dz = goal.z - worker.getZ(), dy = target.getY() - worker.getY();
    double max = worker.job().equals("lenador") ? 6.5 : 3.2;
    return dx * dx + dz * dz > max || dy > (worker.job().equals("lenador") ? 14 : 4) || dy < -3 ? null : target;
  }

  @Override public void tick() {
    if (travel != null) {
      travelTick();
      return;
    }
    if (target == null) return;
    time++;
    worker.getLookControl().lookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
    BlockPos now = reachable();
    if (target == null) return;
    if (now == null) {
      endAnimation();
      progress = 0;
      BlockPos spot = spotNear(target);
      if (time % 10 == 1) {
        BlockPos go = spot != null ? spot : target;
        worker.getNavigation().startMovingTo(go.getX() + 0.5, go.getY(), go.getZ() + 0.5, 1.1);
      }
      // detecta si está atascado (hoyo, pared, escalón alto)
      if (time % 10 == 0) {
        stuck = worker.getPos().squaredDistanceTo(last) < 0.1 ? stuck + 1 : 0;
        last = worker.getPos();
      }
      if (stuck >= 3 || time >= 100) {
        if (spot != null && worker.getBlockPos().getSquaredDistance(spot) > 1) {
          hopTo(spot);
          stuck = 0;
          time = 0;
        } else {
          unreachable.add(target);
          target = null;
          cooldown = 0;
        }
      }
      return;
    }
    time = 0;
    worker.getNavigation().stop();
    if (!now.equals(digging)) {
      endAnimation();
      digging = now.toImmutable();
      progress = 0;
    }
    BlockState state = at(digging);
    worker.held = state.isAir() ? worker.findTool() : toolFor(state);
    worker.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, worker.held.copy());
    worker.setWorking(true);
    if (progress % 6 == 0) {
      worker.swingHand(Hand.MAIN_HAND);
      worker.playSound(state.isAir() ? SoundEvents.ITEM_HOE_TILL
          : state.getSoundGroup().getHitSound(), 0.5f, 1f);
    }
    if (!state.isAir() && !worker.job().equals("granjero"))
      worker.getWorld().setBlockBreakingInfo(worker.getId(), digging, Math.min(9, progress * 9 / worker.workTicks()));
    if (++progress >= worker.workTicks()) {
      work(digging, state);
      endAnimation();
      target = null;
      cooldown = 0;
    }
  }

  private void travelTick() {
    boolean toChest = travel.equals(worker.chest);
    worker.setStatus(toChest ? WorkerEntity.DEPOSIT : WorkerEntity.RETURNING);
    if (worker.getPos().squaredDistanceTo(Vec3d.ofBottomCenter(travel)) <= (toChest ? 6 : 2)) {
      if (toChest) worker.deposit();
      arrive();
      return;
    }
    if (time++ % 10 == 0) worker.getNavigation().startMovingTo(
        travel.getX() + 0.5, travel.getY(), travel.getZ() + 0.5, 1.1);
    if (time >= 299) {
      if (!toChest) worker.refreshPositionAndAngles(travel, worker.getYaw(), 0);
      arrive();
    }
  }

  private void arrive() {
    worker.command = 0;
    travel = null;
    cooldown = 0;
  }

  private void work(BlockPos pos, BlockState state) {
    ServerWorld world = (ServerWorld) worker.getWorld();
    if (state.isAir()) {
      int slot = seedSlot(null);
      if (slot >= 0 && worker.inventory.getStack(slot).getItem() instanceof BlockItem item) {
        world.setBlockState(pos, item.getBlock().getDefaultState());
        worker.inventory.getStack(slot).decrement(1);
        worker.inventory.markDirty();
      }
      return;
    }
    if (state.getBlock() instanceof CropBlock crop && !crop.isMature(state)) {
      if (hasBoneMeal() && BoneMealItem.useOnFertilizable(worker.inventory.getStack(30), world, pos))
        world.syncWorldEvent(1505, pos, 15);
      return;
    }
    int wood = Filters.find(Filters.WOODS, state);
    worker.addXp(Filters.find(Filters.ORES, state) >= 0 ? 3 : 1);
    List<ItemStack> drops = Block.getDroppedStacks(state, world, pos, world.getBlockEntity(pos),
        worker, toolFor(state));
    if (state.getBlock() instanceof CropBlock crop) {
      // replanta gastando una semilla de la cosecha o, si no hay, del almacén
      boolean planted = false;
      for (ItemStack drop : drops)
        if (!planted && drop.getItem() instanceof BlockItem item && item.getBlock() == crop) {
          drop.decrement(1);
          planted = true;
        }
      if (!planted && seedSlot(crop) >= 0) {
        worker.inventory.getStack(seedSlot(crop)).decrement(1);
        planted = true;
      }
      world.setBlockState(pos, planted ? crop.withAge(0) : Blocks.AIR.getDefaultState());
    } else {
      world.breakBlock(pos, false);
      if (wood >= 0 && worker.mode() == 0) replant(world, pos, wood);
    }
    // nivel 3 y 5: a veces consigue un objeto extra
    int chance = worker.level() >= 5 ? 40 : worker.level() >= 3 ? 20 : 0;
    if (!drops.isEmpty() && !drops.get(0).isEmpty() && world.random.nextInt(100) < chance)
      drops.get(0).increment(1);
    for (ItemStack drop : drops) {
      if (drop.isEmpty()) continue;
      ItemStack rest = worker.store(drop);
      if (!rest.isEmpty()) Block.dropStack(world, pos, rest);
    }
  }

  private void replant(ServerWorld world, BlockPos pos, int wood) {
    if (!at(pos.down()).isIn(BlockTags.DIRT)) return;
    Item sapling = Filters.SAPLINGS[wood];
    for (int i : worker.storageSlots())
      if (worker.inventory.getStack(i).isOf(sapling) && sapling instanceof BlockItem item) {
        world.setBlockState(pos, item.getBlock().getDefaultState());
        worker.inventory.getStack(i).decrement(1);
        return;
      }
  }
}
