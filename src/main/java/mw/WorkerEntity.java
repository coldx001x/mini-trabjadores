package mw;

import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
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
  public final SimpleInventory inventory = new SimpleInventory(27);
  public BlockPos home;

  public WorkerEntity(EntityType<? extends PathAwareEntity> type, World world) {
    super(type, world);
    setPersistent();
    setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
  }

  public String job() { return Registries.ENTITY_TYPE.getId(getType()).getPath(); }

  public ItemStack findTool() {
    TagKey<net.minecraft.item.Item> tag = switch (job()) {
      case "minero" -> ItemTags.PICKAXES;
      case "granjero" -> ItemTags.HOES;
      default -> ItemTags.AXES;
    };
    for (int i = 0; i < inventory.size(); i++)
      if (inventory.getStack(i).isIn(tag)) return inventory.getStack(i);
    return ItemStack.EMPTY;
  }

  public boolean hasSpace() {
    for (int i = 0; i < inventory.size(); i++)
      if (inventory.getStack(i).isEmpty()) return true;
    return false;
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
      if (age % 20 == 0) equipStack(EquipmentSlot.MAINHAND, findTool().copy());
    }
  }

  @Override protected ActionResult interactMob(PlayerEntity player, Hand hand) {
    if (getWorld().isClient) return ActionResult.SUCCESS;
    if (player.isSneaking()) {
      dropInventory();
      dropStack(new ItemStack(Mod.ITEMS.get(job())));
      discard();
    } else {
      player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
          (syncId, playerInv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, playerInv, inventory),
          getDisplayName()));
    }
    return ActionResult.CONSUME;
  }

  @Override protected void dropInventory() {
    ItemScatterer.spawn(getWorld(), this, inventory);
    inventory.clear();
  }

  @Override public void writeCustomDataToNbt(NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.put("Inventory", inventory.toNbtList(getRegistryManager()));
    if (home != null) nbt.putLong("Home", home.asLong());
  }

  @Override public void readCustomDataFromNbt(NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    inventory.readNbtList(nbt.getList("Inventory", NbtElement.COMPOUND_TYPE), getRegistryManager());
    if (nbt.contains("Home")) home = BlockPos.fromLong(nbt.getLong("Home"));
  }
}
