package mw;

import java.util.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

/** Bloques colocados por jugadores, guardados con el mundo. */
public class Placed extends PersistentState {
  private final Set<Long> set = new HashSet<>();
  private static final PersistentState.Type<Placed> TYPE = new PersistentState.Type<>(Placed::new,
      (nbt, lookup) -> {
        Placed p = new Placed();
        for (long l : nbt.getLongArray("Pos")) p.set.add(l);
        return p;
      }, null);

  public static Placed get(ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, "miniworkers_placed");
  }
  public void add(BlockPos pos) { if (set.add(pos.asLong())) markDirty(); }
  public boolean has(BlockPos pos) { return set.contains(pos.asLong()); }

  @Override public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
    nbt.putLongArray("Pos", set.stream().mapToLong(Long::longValue).toArray());
    return nbt;
  }
}
