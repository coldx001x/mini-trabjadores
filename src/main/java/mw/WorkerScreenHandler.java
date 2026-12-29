package mw;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class WorkerScreenHandler extends ScreenHandler {
  public static final int WORKER_SLOTS = WorkerEntity.SIZE;
  public final WorkerEntity worker;
  public int tab = 1, page = 0; // solo los usa la pantalla

  public WorkerScreenHandler(int syncId, PlayerInventory player, Integer entityId) {
    this(syncId, player, player.player.getWorld().getEntityById(entityId) instanceof WorkerEntity w ? w : null,
        new SimpleInventory(WorkerEntity.SIZE));
  }

  public WorkerScreenHandler(int syncId, PlayerInventory player, WorkerEntity worker) {
    this(syncId, player, worker, worker.inventory);
  }

  private boolean is(String job) { return worker != null && worker.job().equals(job); }

  private WorkerScreenHandler(int syncId, PlayerInventory player, WorkerEntity worker, Inventory inv) {
    super(Mod.SCREEN, syncId);
    this.worker = worker;
    for (int i = 0; i < WorkerEntity.SIZE; i++) addSlot(workerSlot(inv, i));
    for (int i = 0; i < 27; i++) addSlot(playerSlot(player, i + 9, 8 + i % 9 * 18, 128 + i / 9 * 18));
    for (int i = 0; i < 9; i++) addSlot(playerSlot(player, i, 8 + i * 18, 186));
  }

  private Slot playerSlot(Inventory inv, int index, int x, int y) {
    return new Slot(inv, index, x, y) {
      @Override public boolean isEnabled() { return tab == 1; }
    };
  }

  private Slot workerSlot(Inventory inv, int index) {
    boolean storage = index >= 2 && index < 29 || index >= 31 && index < 58;
    int k = index < 29 ? index - 2 : index - 31 + 27; // posición dentro del almacén
    int x, y = 36;
    if (storage) {
      x = 8 + k % 27 % 9 * 18;
      y = 58 + k % 27 / 9 * 18;
    } else if (index >= 58) x = 80 + (index - 58) * 18;
    else x = index == 0 ? 8 : index == 1 ? 44 : 26;
    return new Slot(inv, index, x, y) {
      @Override public boolean isEnabled() {
        if (tab != 1) return false;
        if (index == WorkerEntity.OUTFIT) return false;
        if (index == 29) return is("minero");
        if (index == 30) return is("granjero");
        if (!storage) return true;
        return k / 27 == page && (worker == null || k < 27 + worker.extraSlots());
      }
      @Override public boolean canInsert(ItemStack s) {
        if (worker == null || index == WorkerEntity.OUTFIT) return false;
        if (storage) return k < 27 + worker.extraSlots();
        return switch (index) {
          case 0 -> worker.isTool(s);
          case 1 -> s.contains(DataComponentTypes.FOOD);
          case 29 -> is("minero") && s.isIn(ItemTags.SHOVELS);
          case 30 -> is("granjero") && s.isOf(Items.BONE_MEAL);
          default -> s.isOf(Mod.GEAR.get(new String[] {"mochila", "botas", "casco", "guantes", "amuleto"}[index - 58]));
        };
      }
      @Override public boolean canTakeItems(PlayerEntity p) {
        // la mochila no se quita mientras sus espacios tengan cosas
        if (index != WorkerEntity.BACKPACK || worker == null) return true;
        int keep = 31 + (worker.level() >= 4 ? 9 : 0);
        for (int i = keep; i < 58; i++) if (!inv.getStack(i).isEmpty()) return false;
        return true;
      }
    };
  }

  @Override public boolean onButtonClick(PlayerEntity player, int id) {
    if (worker == null || !canUse(player)) return false;
    if (id == 9) worker.pickUp(player);
    else worker.button(id);
    return true;
  }

  @Override public boolean canUse(PlayerEntity player) {
    return worker != null && worker.isAlive() && player.squaredDistanceTo(worker) < 64;
  }

  @Override public ItemStack quickMove(PlayerEntity player, int index) {
    Slot slot = slots.get(index);
    if (worker == null || !slot.hasStack() || !slot.canTakeItems(player)) return ItemStack.EMPTY;
    ItemStack stack = slot.getStack();
    ItemStack copy = stack.copy();
    if (index < WORKER_SLOTS) {
      if (!insertItem(stack, WORKER_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
    } else {
      boolean moved = false;
      for (int i : new int[] {58, 59, 60, 61, 62, 0, 29, 30, 1})
        if (!moved && slots.get(i).canInsert(stack)) moved = insertItem(stack, i, i + 1, false);
      if (!moved) moved = insertItem(stack, 2, 29, false);
      if (!moved && worker.extraSlots() > 0) moved = insertItem(stack, 31, 31 + worker.extraSlots(), false);
      if (!moved) return ItemStack.EMPTY;
    }
    if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
    else slot.markDirty();
    return copy;
  }
}
