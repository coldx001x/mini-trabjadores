package mw.mixin;

import mw.Placed;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin {
  @Inject(method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
      at = @At("RETURN"))
  private void miniworkers$record(ItemPlacementContext ctx, CallbackInfoReturnable<ActionResult> cir) {
    if (cir.getReturnValue().isAccepted() && ctx.getWorld() instanceof ServerWorld world) {
      Block block = world.getBlockState(ctx.getBlockPos()).getBlock();
      if (!(block instanceof SaplingBlock) && !(block instanceof CropBlock))
        Placed.get(world).add(ctx.getBlockPos());
    }
  }
}
