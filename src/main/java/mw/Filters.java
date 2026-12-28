package mw;

import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class Filters {
  public record Entry(String name, TagKey<Block> tag, Block block, Item icon) {
    public boolean matches(BlockState state) { return tag != null ? state.isIn(tag) : state.isOf(block); }
  }
  private static Entry tag(String name, String id, Item icon) {
    return new Entry(name, TagKey.of(RegistryKeys.BLOCK, Identifier.ofVanilla(id)), null, icon);
  }

  public static final Entry[] ORES = {
    tag("Carbón", "coal_ores", Items.COAL), tag("Hierro", "iron_ores", Items.RAW_IRON),
    tag("Cobre", "copper_ores", Items.RAW_COPPER), tag("Oro", "gold_ores", Items.RAW_GOLD),
    tag("Redstone", "redstone_ores", Items.REDSTONE), tag("Lapislázuli", "lapis_ores", Items.LAPIS_LAZULI),
    tag("Diamante", "diamond_ores", Items.DIAMOND), tag("Esmeralda", "emerald_ores", Items.EMERALD),
    new Entry("Cuarzo", null, Blocks.NETHER_QUARTZ_ORE, Items.QUARTZ),
    new Entry("Restos ancestrales", null, Blocks.ANCIENT_DEBRIS, Items.ANCIENT_DEBRIS)};

  public static final Entry[] WOODS = {
    tag("Roble", "oak_logs", Items.OAK_LOG), tag("Abeto", "spruce_logs", Items.SPRUCE_LOG),
    tag("Abedul", "birch_logs", Items.BIRCH_LOG), tag("Jungla", "jungle_logs", Items.JUNGLE_LOG),
    tag("Acacia", "acacia_logs", Items.ACACIA_LOG), tag("Roble oscuro", "dark_oak_logs", Items.DARK_OAK_LOG),
    tag("Mangle", "mangrove_logs", Items.MANGROVE_LOG), tag("Cerezo", "cherry_logs", Items.CHERRY_LOG)};

  public static Entry[] of(String job) {
    return switch (job) { case "minero" -> ORES; case "lenador" -> WOODS; default -> new Entry[0]; };
  }

  public static int find(Entry[] list, BlockState state) {
    for (int i = 0; i < list.length; i++) if (list[i].matches(state)) return i;
    return -1;
  }
}
