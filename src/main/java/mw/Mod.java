package mw;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class Mod implements ModInitializer {
  public static final String[] JOBS = {"minero", "granjero", "lenador"};
  public static final Map<String, EntityType<WorkerEntity>> TYPES = new LinkedHashMap<>();
  public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

  public static final ScreenHandlerType<WorkerScreenHandler> SCREEN =
      new ExtendedScreenHandlerType<>(
          (syncId, inv, data) -> new WorkerScreenHandler(syncId, inv, data), PacketCodecs.VAR_INT);

  public static Identifier id(String path) { return Identifier.of("miniworkers", path); }

  @Override public void onInitialize() {
    Registry.register(Registries.SCREEN_HANDLER, id("worker"), SCREEN);
    for (String job : JOBS) {
      EntityType<WorkerEntity> type = Registry.register(Registries.ENTITY_TYPE, id(job),
          EntityType.Builder.<WorkerEntity>create(WorkerEntity::new, SpawnGroup.MISC)
              .dimensions(0.35f, 0.95f).build(job));
      FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes()
          .add(EntityAttributes.GENERIC_MAX_HEALTH, 40)
          .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3));
      TYPES.put(job, type);
      ITEMS.put(job, Registry.register(Registries.ITEM, id(job), new WorkerItem(type)));
    }
    Registry.register(Registries.ITEM_GROUP, id("grupo"), FabricItemGroup.builder()
        .icon(() -> new ItemStack(ITEMS.get("minero")))
        .displayName(Text.translatable("itemGroup.miniworkers"))
        .entries((ctx, entries) -> ITEMS.values().forEach(entries::add))
        .build());
  }
}
