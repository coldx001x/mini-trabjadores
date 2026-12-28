package mw;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.*;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.*;
import net.minecraft.screen.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorkerEntity extends PathAwareEntity {
  // 0 = herramienta, 1 = comida, 2..28 = almacén
  public final SimpleInventory inventory = new SimpleInventory(31);
  private static final TrackedData<Boolean> WORKING =
      DataTracker.registerData(WorkerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final TrackedData<Boolean> ORES_ONLY =
      DataTracker.registerData(WorkerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
  private static final TrackedData<Integer> FILTER =
      DataTracker.registerData(WorkerEntity.class, TrackedDataHandlerRegistry.INTEGER);
  public ItemStack held = ItemStack.EMPTY;
  public BlockPos home;

  public WorkerEntity(EntityType<? extends PathAwareEntity> type, World world) {
    super(type, world);
    setPersistent();
    setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
    setEquipmentDropChance(EquipmentSlot.OFFHAND, 0f);
  }

  @Override protected void initDataTracker(DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(WORKING, false);
    builder.add(FILTER, -1);
    builder.add(ORES_ONLY, true);
  }

  public boolean oresOnly() { return dataTracker.get(ORES_ONLY); }
  public void toggleOres() { dataTracker.set(ORES_ONLY, !oresOnly()); }
  public boolean allows(int i) { return (dataTracker.get(FILTER) & (1 << i)) != 0; }
  public void toggleFilter(int i) { dataTracker.set(FILTER, dataTracker.get(FILTER) ^ (1 << i)); }

  public ItemStack findShovel() {
    ItemStack stack = inventory.getStack(29);
    return job().equals("minero") && stack.isIn(ItemTags.SHOVELS) ? stack : ItemStack.EMPTY;
  }

  public boolean isWorking() { return dataTracker.get(WORKING); }
  public void setWorking(boolean value) { dataTracker.set(WORKING, value); }

  public String job() { return Registries.ENTITY_TYPE.getId(getType()).getPath(); }

  public boolean isTool(ItemStack stack) {
    TagKey<net.minecraft.item.Item> tag = switch (job()) {
      case "minero" -> ItemTags.PICKAXES;
      case "granjero" -> ItemTags.HOES;
      default -> ItemTags.AXES;
    };
    return stack.isIn(tag);
  }

  public ItemStack findTool() {
    ItemStack stack = inventory.getStack(0);
    return isTool(stack) ? stack : ItemStack.EMPTY;
  }

  public boolean hasSpace() {
    for (int i = 2; i < 29; i++)
      if (inventory.getStack(i).isEmpty()) return true;
    return false;
  }

  public ItemStack store(ItemStack stack) {
    ItemStack rest = stack.copy();
    // primero completa montones, luego usa huecos vacíos (solo el almacén)
    for (int i = 2; i < 29 && !rest.isEmpty(); i++) {
      ItemStack slot = inventory.getStack(i);
      if (!slot.isEmpty() && ItemStack.areItemsAndComponentsEqual(slot, rest)) {
        int n = Math.min(rest.getCount(), slot.getMaxCount() - slot.getCount());
        slot.increment(n);
        rest.decrement(n);
      }
    }
    for (int i = 2; i < 29 && !rest.isEmpty(); i++)
      if (inventory.getStack(i).isEmpty()) {
        inventory.setStack(i, rest.copy());
        rest.setCount(0);
      }
    inventory.markDirty();
    return rest;
  }

  @Override protected void initGoals() {
    goalSelector.add(0, new SwimGoal(this));
    goalSelector.add(1, new WorkGoal(this));
    goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 6f));
  }

  @Override public void tick() {
    super.tick();
    if (!getWorld().isClient) {
      if (home == null) home = getBlockPos();
      if (age % 10 == 0) {
        equipStack(EquipmentSlot.MAINHAND, (held.isEmpty() ? findTool() : held).copy());
        equipStack(EquipmentSlot.OFFHAND, inventory.getStack(1).copy());
      }
      if (age % 40 == 0 && getHealth() < getMaxHealth()) eat();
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

  @Override protected ActionResult interactMob(PlayerEntity player, Hand hand) {
    if (getWorld().isClient) return ActionResult.SUCCESS;
    if (isRemoved() || !isAlive()) return ActionResult.PASS;
    if (player.isSneaking()) {
      player.getInventory().offerOrDrop(pack());
      discard();
    } else {
      player.openHandledScreen(new ExtendedScreenHandlerFactory<Integer>() {
        @Override public Integer getScreenOpeningData(ServerPlayerEntity p) { return getId(); }
        @Override public Text getDisplayName() { return WorkerEntity.this.getDisplayName(); }
        @Override public ScreenHandler createMenu(int syncId, PlayerInventory playerInv, PlayerEntity p) {
          return new WorkerScreenHandler(syncId, playerInv, WorkerEntity.this);
        }
      });
    }
    return ActionResult.CONSUME;
  }

  /** Convierte al trabajador en objeto con todo lo que lleva dentro. */
  private ItemStack pack() {
    NbtCompound data = new NbtCompound();
    DefaultedList<ItemStack> items = DefaultedList.ofSize(31, ItemStack.EMPTY);
    for (int i = 0; i < 31; i++) items.set(i, inventory.getStack(i));
    Inventories.writeNbt(data, items, getRegistryManager());
    data.putFloat("Health", getHealth());
    data.putBoolean("OresOnly", oresOnly());
    data.putInt("Filter", dataTracker.get(FILTER));
    ItemStack stack = new ItemStack(Mod.ITEMS.get(job()));
    stack.set(DataComponentTypes.MAX_STACK_SIZE, 1);
    stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(data));
    inventory.clear();
    return stack;
  }

  public void unpack(NbtCompound data) {
    DefaultedList<ItemStack> items = DefaultedList.ofSize(31, ItemStack.EMPTY);
    Inventories.readNbt(data, items, getRegistryManager());
    for (int i = 0; i < 31; i++) inventory.setStack(i, items.get(i));
    setHealth(data.getFloat("Health"));
    dataTracker.set(ORES_ONLY, data.getBoolean("OresOnly"));
    if (data.contains("Filter")) dataTracker.set(FILTER, data.getInt("Filter"));
  }

  @Override protected void dropInventory() {
    ItemScatterer.spawn(getWorld(), this, inventory);
    inventory.clear();
  }

  @Override public void writeCustomDataToNbt(NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    DefaultedList<ItemStack> items = DefaultedList.ofSize(31, ItemStack.EMPTY);
    for (int i = 0; i < 31; i++) items.set(i, inventory.getStack(i));
    Inventories.writeNbt(nbt, items, getRegistryManager());
    if (home != null) nbt.putLong("Home", home.asLong());
    nbt.putBoolean("OresOnly", oresOnly());
    nbt.putInt("Filter", dataTracker.get(FILTER));
  }

  @Override public void readCustomDataFromNbt(NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    DefaultedList<ItemStack> items = DefaultedList.ofSize(31, ItemStack.EMPTY);
    Inventories.readNbt(nbt, items, getRegistryManager());
    for (int i = 0; i < 31; i++) inventory.setStack(i, items.get(i));
    // objetos guardados con la versión 2
    for (NbtElement e : nbt.getList("Inventory", NbtElement.COMPOUND_TYPE))
      ItemStack.fromNbt(getRegistryManager(), e).ifPresent(old -> {
        if (isTool(old) && inventory.getStack(0).isEmpty()) inventory.setStack(0, old);
        else store(old);
      });
    var health = getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
    if (health != null && health.getBaseValue() < 40) {
      health.setBaseValue(40);
      setHealth(40);
    }
    if (nbt.contains("OresOnly")) dataTracker.set(ORES_ONLY, nbt.getBoolean("OresOnly"));
    if (nbt.contains("Filter")) dataTracker.set(FILTER, nbt.getInt("Filter"));
    if (nbt.contains("Home")) home = BlockPos.fromLong(nbt.getLong("Home"));
  }
}
