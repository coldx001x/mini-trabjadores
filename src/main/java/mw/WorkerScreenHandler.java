package mw;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class WorkerScreenHandler extends ScreenHandler {
  public final WorkerEntity worker;

  public WorkerScreenHandler(int syncId, PlayerInventory player, Integer entityId) {
    this(syncId, player, player.player.getWorld().getEntityById(entityId) instanceof WorkerEntity w ? w : null,
        new SimpleInventory(29));
  }

  public WorkerScreenHandler(int syncId, PlayerInventory player, WorkerEntity worker) {
    this(syncId, player, worker, worker.inventory);
  }

  private WorkerScreenHandler(int syncId, PlayerInventory player, WorkerEntity worker, Inventory inv) {
    super(Mod.SCREEN, syncId);
    this.worker = worker;
    addSlot(new Slot(inv, 0, 8, 18) {
      @Override public boolean canInsert(ItemStack s) { return worker != null && worker.isTool(s); }
    });
    addSlot(new Slot(inv, 1, 8, 54) {
      @Override public boolean canInsert(ItemStack s) { return s.contains(DataComponentTypes.FOOD); }
    });
    for (int i = 0; i < 27; i++)
      addSlot(new Slot(inv, i + 2, 8 + i % 9 * 18, 86 + i / 9 * 18));
    for (int i = 0; i < 27; i++)
      addSlot(new Slot(player, i + 9, 8 + i % 9 * 18, 154 + i / 9 * 18));
    for (int i = 0; i < 9; i++)
      addSlot(new Slot(player, i, 8 + i * 18, 212));
  }

  @Override public boolean onButtonClick(PlayerEntity player, int id) {
    if (id != 0 || worker == null || !canUse(player)) return false;
    worker.toggleOres();
    return true;
  }

  @Override public boolean canUse(PlayerEntity player) {
    return worker != null && worker.isAlive() && player.squaredDistanceTo(worker) < 64;
  }

  @Override public ItemStack quickMove(PlayerEntity player, int index) {
    Slot slot = slots.get(index);
    if (!slot.hasStack()) return ItemStack.EMPTY;
    ItemStack stack = slot.getStack();
    ItemStack copy = stack.copy();
    if (index < 29) {
      if (!insertItem(stack, 29, slots.size(), true)) return ItemStack.EMPTY;
    } else {
      boolean moved = slots.get(0).canInsert(stack) && insertItem(stack, 0, 1, false);
      if (!moved) moved = slots.get(1).canInsert(stack) && insertItem(stack, 1, 2, false);
      if (!moved && !insertItem(stack, 2, 29, false)) return ItemStack.EMPTY;
    }
    if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
    else slot.markDirty();
    return copy;
  }
}
