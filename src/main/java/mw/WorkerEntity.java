package mw;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.*;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

public class WorkerEntity extends PathAwareEntity {
  // 0 herramienta, 1 comida, 2-28 almacén, 29 pala, 30 polvo de hueso,
  // 31-57 almacén extra, 58 mochila, 59 botas, 60 casco, 61 guantes, 62 amuleto
  public static final int SIZE = 64, OUTFIT = 63, BACKPACK = 58, BOOTS = 59, HELMET = 60, GLOVES = 61, AMULET = 62;
  public static final int[] LEVEL_XP = {0, 30, 100, 250, 500};
  public static final int IDLE = 0, WORK = 1, NO_TOOL = 2, FULL = 3, RETURNING = 4, DEPOSIT = 5, PAUSED = 6;
  public static final int F_PAUSED = 1, F_NO_PROTECT = 2, F_NO_AUTO = 4;

  private static final TrackedData<Boolean> WORKING = bool(), CLASSIC = bool();
  private static final TrackedData<Integer> MODE = num(), RADIUS = num(), DOWN = num(), UP = num(),
      FILTER = num(), FLAGS = num(), XP = num(), STATUS = num(), LINKS = num();

  private static TrackedData<Boolean> bool() {
    return DataTracker.registerData(WorkerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  }
  private static TrackedData<Integer> num() {
    return DataTracker.registerData(WorkerEntity.class, TrackedDataHandlerRegistry.INTEGER);
  }

  public final SimpleInventory inventory = new SimpleInventory(SIZE);
  public ItemStack held = ItemStack.EMPTY;
  public BlockPos home, chest, zoneA, zoneB;
  public Direction dir = Direction.NORTH;
  public int command; // 0 nada, 1 vaciar, 2 volver

  public WorkerEntity(EntityType<? extends PathAwareEntity> type, World world) {
    super(type, world);
    setPersistent();
    setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
    setEquipmentDropChance(EquipmentSlot.OFFHAND, 0f);
  }

  @Override protected void initDataTracker(DataTracker.Builder b) {
    super.initDataTracker(b);
    b.add(WORKING, false); b.add(CLASSIC, false); b.add(MODE, 0); b.add(RADIUS, 8); b.add(DOWN, 3); b.add(UP, 3);
    b.add(FILTER, -1); b.add(FLAGS, 0); b.add(XP, 0); b.add(STATUS, 0); b.add(LINKS, 0);
  }

  public boolean classicSkin() { return dataTracker.get(CLASSIC); }
  public String job() { return Registries.ENTITY_TYPE.getId(getType()).getPath(); }
  public boolean isWorking() { return dataTracker.get(WORKING); }
  public void setWorking(boolean v) { dataTracker.set(WORKING, v); }
  public int mode() { return dataTracker.get(MODE); }
  public int baseRadius() { return dataTracker.get(RADIUS); }
  public int radius() { return baseRadius() + (has(AMULET) ? 4 : 0); }
  public int digDown() { return dataTracker.get(DOWN); }
  public int digUp() { return dataTracker.get(UP); }
  public boolean allows(int i) { return (dataTracker.get(FILTER) & (1 << i)) != 0; }
  public boolean flag(int f) { return (dataTracker.get(FLAGS) & f) != 0; }
  public int xp() { return dataTracker.get(XP); }
  public void addXp(int n) { dataTracker.set(XP, Math.min(9999, xp() + n)); }
  public int level() {
    int level = 1;
    for (int i = 1; i < LEVEL_XP.length; i++) if (xp() >= LEVEL_XP[i]) level = i + 1;
    return level;
  }
  public int status() { return dataTracker.get(STATUS); }
  public void setStatus(int s) { dataTracker.set(STATUS, s); }
  public int links() { return dataTracker.get(LINKS); }
  private void syncLinks() { dataTracker.set(LINKS, (chest != null ? 1 : 0) | (zoneA != null ? 2 : 0)); }
  public boolean has(int slot) { return !inventory.getStack(slot).isEmpty(); }
  public int workTicks() { return Math.max(10, 30 - (level() >= 2 ? 6 : 0) - (has(GLOVES) ? 8 : 0)); }

  public int extraSlots() { return (level() >= 4 ? 9 : 0) + (has(BACKPACK) ? 18 : 0); }
  public int[] storageSlots() {
    int[] out = new int[27 + extraSlots()];
    for (int i = 0; i < out.length; i++) out[i] = i < 27 ? i + 2 : i - 27 + 31;
    return out;
  }
  public boolean hasSpace() {
    for (int i : storageSlots()) if (inventory.getStack(i).isEmpty()) return true;
    return false;
  }
  public ItemStack store(ItemStack stack) {
    ItemStack rest = stack.copy();
    for (int i : storageSlots()) {
      ItemStack s = inventory.getStack(i);
      if (!rest.isEmpty() && !s.isEmpty() && ItemStack.areItemsAndComponentsEqual(s, rest)) {
        int n = Math.min(rest.getCount(), s.getMaxCount() - s.getCount());
        s.increment(n);
        rest.decrement(n);
      }
    }
    for (int i : storageSlots())
      if (!rest.isEmpty() && inventory.getStack(i).isEmpty()) {
        inventory.setStack(i, rest.copy());
        rest.setCount(0);
      }
    inventory.markDirty();
    return rest;
  }

  public boolean isTool(ItemStack stack) {
    TagKey<Item> tag = switch (job()) {
      case "minero" -> ItemTags.PICKAXES;
      case "granjero" -> ItemTags.HOES;
      default -> ItemTags.AXES;
    };
    return stack.isIn(tag);
  }
  public ItemStack findTool() {
    ItemStack s = inventory.getStack(0);
    return isTool(s) ? s : ItemStack.EMPTY;
  }
  public ItemStack findShovel() {
    ItemStack s = inventory.getStack(29);
    return job().equals("minero") && s.isIn(ItemTags.SHOVELS) ? s : ItemStack.EMPTY;
  }

  /** ¿La posición está dentro de la zona asignada (o del radio)? */
  public boolean inArea(BlockPos p) {
    int[] a = area();
    return p.getX() >= a[0] && p.getX() <= a[3] && p.getY() >= a[1] && p.getY() <= a[4]
        && p.getZ() >= a[2] && p.getZ() <= a[5];
  }
  /** minX, minY, minZ, maxX, maxY, maxZ */
  public int[] area() {
    int down = job().equals("minero") ? digDown() : 1;
    int up = job().equals("minero") ? digUp() : job().equals("lenador") ? 12 : 2;
    if (zoneA != null && zoneB != null)
      return new int[] {Math.min(zoneA.getX(), zoneB.getX()), Math.min(zoneA.getY(), zoneB.getY()) - down,
          Math.min(zoneA.getZ(), zoneB.getZ()), Math.max(zoneA.getX(), zoneB.getX()),
          Math.max(zoneA.getY(), zoneB.getY()) + up, Math.max(zoneA.getZ(), zoneB.getZ())};
    int r = radius();
    return new int[] {home.getX() - r, home.getY() - down, home.getZ() - r,
        home.getX() + r, home.getY() + up, home.getZ() + r};
  }

  @Override protected void initGoals() {
    goalSelector.add(0, new SwimGoal(this));
    goalSelector.add(1, new WorkGoal(this));
    goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 6f));
  }

  @Override public void tick() {
    super.tick();
    if (getWorld().isClient) return;
    if (home == null) home = getBlockPos();
    if (age % 10 == 0) {
      equipStack(EquipmentSlot.MAINHAND, (held.isEmpty() ? findTool() : held).copy());
      equipStack(EquipmentSlot.OFFHAND, inventory.getStack(1).copy());
      var speed = getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
      if (speed != null) speed.setBaseValue(has(BOOTS) ? 0.42 : 0.3);
    }
    if (age % 40 == 0 && getHealth() < getMaxHealth()) {
      eat();
      if (level() >= 5) heal(1);
    }
    if (age % 20 == 0 && job().equals("lenador")) collect();
  }

  private void collect() {
    for (ItemEntity e : getWorld().getEntitiesByClass(ItemEntity.class, getBoundingBox().expand(5),
        d -> d.isAlive() && (d.getStack().isIn(ItemTags.SAPLINGS) || d.getStack().isOf(Items.APPLE)))) {
      ItemStack rest = store(e.getStack());
      if (rest.isEmpty()) e.discard(); else e.setStack(rest);
    }
  }

  private void eat() {
    ItemStack stack = inventory.getStack(1);
    FoodComponent food = stack.get(DataComponentTypes.FOOD);
    if (food == null) return;
    heal(food.nutrition());
    stack.decrement(1);
    inventory.markDirty();
    playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.6f, 1.4f);
  }

  /** Vacía el almacén en el cofre enlazado; conserva una pila de cada semilla o brote. */
  public boolean deposit() {
    if (chest == null) return false;
    BlockState state = getWorld().getBlockState(chest);
    Inventory target = null;
    if (state.getBlock() instanceof ChestBlock block)
      target = ChestBlock.getInventory(block, state, getWorld(), chest, true);
    else if (getWorld().getBlockEntity(chest) instanceof Inventory inv) target = inv;
    if (target == null) return false;
    java.util.Set<Item> kept = new java.util.HashSet<>();
    for (int i : storageSlots()) {
      ItemStack s = inventory.getStack(i);
      if (s.isEmpty()) continue;
      boolean seed = s.isIn(ItemTags.SAPLINGS)
          || (s.getItem() instanceof BlockItem b && b.getBlock() instanceof net.minecraft.block.CropBlock);
      if (seed && kept.add(s.getItem())) continue;
      for (int j = 0; j < target.size() && !s.isEmpty(); j++) {
        ItemStack t = target.getStack(j);
        if (!t.isEmpty() && ItemStack.areItemsAndComponentsEqual(t, s)) {
          int n = Math.min(s.getCount(), t.getMaxCount() - t.getCount());
          t.increment(n);
          s.decrement(n);
        }
      }
      for (int j = 0; j < target.size() && !s.isEmpty(); j++)
        if (target.getStack(j).isEmpty() && target.isValid(j, s)) target.setStack(j, s.split(s.getCount()));
    }
    target.markDirty();
    inventory.markDirty();
    return true;
  }

  @Override public boolean damage(DamageSource source, float amount) {
    return super.damage(source, has(HELMET) ? amount * 0.6f : amount);
  }

  @Override protected ActionResult interactMob(PlayerEntity player, Hand hand) {
    ItemStack inHand = player.getStackInHand(hand);
    if (inHand.isOf(Items.NAME_TAG)) return ActionResult.PASS;
    if (getWorld().isClient) return ActionResult.SUCCESS;
    if (isRemoved() || !isAlive()) return ActionResult.PASS;
    if (inHand.getItem() instanceof WandItem) assign(player, WandItem.data(inHand));
    else if (player.isSneaking()) pickUp(player);
    else player.openHandledScreen(new ExtendedScreenHandlerFactory<Integer>() {
      @Override public Integer getScreenOpeningData(ServerPlayerEntity p) { return getId(); }
      @Override public Text getDisplayName() { return WorkerEntity.this.getDisplayName(); }
      @Override public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity p) {
        return new WorkerScreenHandler(syncId, inv, WorkerEntity.this);
      }
    });
    return ActionResult.CONSUME;
  }

  private void assign(PlayerEntity player, NbtCompound nbt) {
    if (player.isSneaking()) {
      chest = zoneA = zoneB = null;
      player.sendMessage(Text.literal("Cofre y zona desvinculados."), true);
    } else if (nbt.contains("Chest") || nbt.contains("B")) {
      if (nbt.contains("Chest")) chest = BlockPos.fromLong(nbt.getLong("Chest"));
      if (nbt.contains("B")) {
        zoneA = BlockPos.fromLong(nbt.getLong("A"));
        zoneB = BlockPos.fromLong(nbt.getLong("B"));
        home = getBlockPos();
      }
      player.sendMessage(Text.literal("Asignado al trabajador."), true);
    } else player.sendMessage(Text.literal("Primero elige un cofre o una zona."), true);
    syncLinks();
  }

  public void pickUp(PlayerEntity player) {
    if (isRemoved()) return;
    NbtCompound data = new NbtCompound();
    writeData(data);
    data.putFloat("Health", getHealth());
    ItemStack stack = new ItemStack(Mod.ITEMS.get(job()));
    stack.set(DataComponentTypes.MAX_STACK_SIZE, 1);
    stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(data));
    inventory.clear();
    player.getInventory().offerOrDrop(stack);
    discard();
  }

  public void unpack(NbtCompound data) {
    // el cofre y la zona no viajan con el objeto
    readData(data);
    setHealth(data.getFloat("Health"));
  }

  public void button(int id) {
    if (id == 0) dataTracker.set(MODE, (mode() + 1) % (job().equals("minero") ? 3 : 2));
    else if (id == 1) dataTracker.set(RADIUS, baseRadius() >= 16 ? 4 : baseRadius() + 4);
    else if (id == 2) dataTracker.set(DOWN, Math.max(0, digDown() - 1));
    else if (id == 3) dataTracker.set(DOWN, Math.min(12, digDown() + 1));
    else if (id == 4) dataTracker.set(UP, Math.max(1, digUp() - 1));
    else if (id == 5) dataTracker.set(UP, Math.min(6, digUp() + 1));
    else if (id == 6) dataTracker.set(FLAGS, dataTracker.get(FLAGS) ^ F_PAUSED);
    else if (id == 7) command = 1;
    else if (id == 8) command = 2;
    else if (id == 30) dataTracker.set(FLAGS, dataTracker.get(FLAGS) ^ F_NO_PROTECT);
    else if (id == 31) dataTracker.set(FLAGS, dataTracker.get(FLAGS) ^ F_NO_AUTO);
    else if (id == 34) dataTracker.set(CLASSIC, !classicSkin());
    else if (id == 32) chest = null;
    else if (id == 33) zoneA = zoneB = null;
    else if (id >= 10 && id < 10 + Filters.of(job()).length)
      dataTracker.set(FILTER, dataTracker.get(FILTER) ^ (1 << (id - 10)));
    syncLinks();
  }

  @Override protected void dropInventory() {
    ItemScatterer.spawn(getWorld(), this, inventory);
    inventory.clear();
  }

  private void writeData(NbtCompound n) {
    DefaultedList<ItemStack> items = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    for (int i = 0; i < SIZE; i++) items.set(i, inventory.getStack(i));
    Inventories.writeNbt(n, items, getRegistryManager());
    n.putInt("Mode", mode()); n.putInt("Radius", baseRadius()); n.putInt("Down", digDown());
    n.putInt("Up", digUp()); n.putInt("Filter", dataTracker.get(FILTER));
    n.putInt("Flags", dataTracker.get(FLAGS)); n.putBoolean("Classic", classicSkin()); n.putInt("Xp", xp());
  }

  private void readData(NbtCompound n) {
    DefaultedList<ItemStack> items = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    Inventories.readNbt(n, items, getRegistryManager());
    for (int i = 0; i < SIZE; i++) inventory.setStack(i, items.get(i));
    if (n.contains("Mode")) dataTracker.set(MODE, n.getInt("Mode"));
    else if (n.contains("OresOnly")) dataTracker.set(MODE, n.getBoolean("OresOnly") ? 0 : 1);
    if (n.contains("Radius")) dataTracker.set(RADIUS, n.getInt("Radius"));
    if (n.contains("Down")) dataTracker.set(DOWN, n.getInt("Down"));
    if (n.contains("Up")) dataTracker.set(UP, n.getInt("Up"));
    if (n.contains("Filter")) dataTracker.set(FILTER, n.getInt("Filter"));
    dataTracker.set(FLAGS, n.getInt("Flags"));
    dataTracker.set(XP, n.getInt("Xp"));
    dataTracker.set(CLASSIC, n.getBoolean("Classic"));
  }

  @Override public void writeCustomDataToNbt(NbtCompound n) {
    super.writeCustomDataToNbt(n);
    writeData(n);
    if (home != null) n.putLong("Home", home.asLong());
    if (chest != null) n.putLong("Chest", chest.asLong());
    if (zoneA != null && zoneB != null) {
      n.putLong("ZoneA", zoneA.asLong());
      n.putLong("ZoneB", zoneB.asLong());
    }
    n.putInt("Dir", dir.getId());
  }

  @Override public void readCustomDataFromNbt(NbtCompound n) {
    super.readCustomDataFromNbt(n);
    readData(n);
    if (n.contains("Home")) home = BlockPos.fromLong(n.getLong("Home"));
    if (n.contains("Chest")) chest = BlockPos.fromLong(n.getLong("Chest"));
    if (n.contains("ZoneA")) {
      zoneA = BlockPos.fromLong(n.getLong("ZoneA"));
      zoneB = BlockPos.fromLong(n.getLong("ZoneB"));
    }
    if (n.contains("Dir")) dir = Direction.byId(n.getInt("Dir"));
    syncLinks();
    var health = getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
    if (health != null && health.getBaseValue() < 40) {
      health.setBaseValue(40);
      setHealth(40);
    }
  }
}
