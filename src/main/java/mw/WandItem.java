package mw;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Vara de capataz: elige un cofre y una zona, y asígnalos a un trabajador. */
public class WandItem extends Item {
  public WandItem() { super(new Item.Settings().maxCount(1)); }

  @Override public void appendTooltip(ItemStack stack, Item.TooltipContext context,
      java.util.List<Text> tooltip, net.minecraft.item.tooltip.TooltipType type) {
    tooltip.add(Text.literal("Asigna cofre y zona a un ayudante").formatted(Formatting.GRAY));
  }

  public static NbtCompound data(ItemStack stack) {
    NbtComponent c = stack.get(DataComponentTypes.CUSTOM_DATA);
    return c == null ? new NbtCompound() : c.copyNbt();
  }

  private static void say(PlayerEntity p, String text) { p.sendMessage(Text.literal(text), true); }

  @Override public ActionResult useOnBlock(ItemUsageContext ctx) {
    World world = ctx.getWorld();
    PlayerEntity player = ctx.getPlayer();
    if (world.isClient || player == null) return ActionResult.SUCCESS;
    BlockPos pos = ctx.getBlockPos();
    NbtCompound nbt = data(ctx.getStack());
    if (world.getBlockEntity(pos) instanceof Inventory) {
      nbt.putLong("Chest", pos.asLong());
      say(player, "Cofre elegido. Haz clic derecho en un trabajador.");
    } else if (!nbt.contains("A") || nbt.contains("B")) {
      nbt.putLong("A", pos.asLong());
      nbt.remove("B");
      say(player, "Esquina 1 marcada. Marca la esquina opuesta.");
    } else {
      nbt.putLong("B", pos.asLong());
      say(player, "Zona lista. Haz clic derecho en un trabajador.");
    }
    ctx.getStack().set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    return ActionResult.SUCCESS;
  }

  @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
    ItemStack stack = player.getStackInHand(hand);
    if (!player.isSneaking()) return TypedActionResult.pass(stack);
    stack.remove(DataComponentTypes.CUSTOM_DATA);
    if (!world.isClient) say(player, "Selección borrada.");
    return TypedActionResult.success(stack);
  }

  @Override public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
    if (!selected || !(world instanceof ServerWorld sw) || !(entity instanceof ServerPlayerEntity p)
        || world.getTime() % 10 != 0) return;
    NbtCompound nbt = data(stack);
    if (!nbt.contains("A")) return;
    BlockPos a = BlockPos.fromLong(nbt.getLong("A"));
    BlockPos b = nbt.contains("B") ? BlockPos.fromLong(nbt.getLong("B")) : a;
    int x1 = Math.min(a.getX(), b.getX()), x2 = Math.max(a.getX(), b.getX()) + 1;
    int z1 = Math.min(a.getZ(), b.getZ()), z2 = Math.max(a.getZ(), b.getZ()) + 1;
    double y = Math.max(a.getY(), b.getY()) + 1.1;
    for (int x = x1; x <= x2; x++) { dot(sw, p, x, y, z1); dot(sw, p, x, y, z2); }
    for (int z = z1; z <= z2; z++) { dot(sw, p, x1, y, z); dot(sw, p, x2, y, z); }
  }

  private static void dot(ServerWorld w, ServerPlayerEntity p, double x, double y, double z) {
    w.spawnParticles(p, ParticleTypes.END_ROD, false, x, y, z, 1, 0, 0, 0, 0);
  }
}
