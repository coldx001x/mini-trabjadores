package mw;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.world.World;

public class BookItem extends Item {
  /** La parte de cliente lo sustituye al iniciar. */
  public static Runnable open = () -> {};
  public static final String[] PAGES = {
    "§lMINI\nTRABAJADORES§r\n\nManual del capataz\n\n1. Ayudantes\n2. Menú\n3. Vara de capataz\n4. Equipo\n5. Niveles\n6. Consejos",
    "§lColocar§r\n\nUsa el objeto del ayudante en el suelo.\n\nClic derecho: abre su menú.\n\nAgachado + clic: lo recoges con todo lo que lleva.",
    "§lMinero§r\n\nUsa pico y pala.\nTrabaja por capas, de arriba abajo.\n\nModos: Minerales, Excavar todo o Túnel.\n\nAjusta cuánto baja y sube.",
    "§lGranjero§r\n\nUsa azada.\nCosecha, replanta y siembra en tierra arada.\n\nCon polvo de hueso acelera cultivos.\n\nPuedes elegir cuáles.",
    "§lLeñador§r\n\nUsa hacha.\nSolo tala árboles con hojas.\n\nReplanta si tiene brotes y recoge brotes y manzanas.",
    "§lMenú§r\n\nInfo: vida, nivel y botones.\n\nObjetos: herramienta, comida y almacén.\n\nTrabajo: modo, radio y filtros.\n\nAjustes: protección y vínculos.",
    "§lVara de capataz§r\n\nCofre: agachado + clic en él.\n\nZona: clic en dos esquinas.\n\nAsignar: clic en el ayudante.\n\nBorrar selección: agachado + clic al aire.",
    "§lEquipo§r\n\nMochila: +18 huecos\nBotas: más rápido\nCasco: menos daño\nGuantes: trabaja más rápido\nAmuleto: +4 radio\n\nVan en Objetos.",
    "§lNiveles§r\n\nGanan XP trabajando.\n\n2: más rápido\n3: a veces un extra\n4: +9 huecos\n5: se curan solos y más extras",
    "§lConsejos§r\n\nSin herramienta no trabajan.\n\nPon comida para que se curen.\n\nProtegen construcciones, pero haz copia de tu mundo."
  };

  public BookItem() { super(new Item.Settings().maxCount(1)); }

  @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
    if (world.isClient) open.run();
    return TypedActionResult.success(player.getStackInHand(hand), world.isClient);
  }

  @Override public void appendTooltip(ItemStack stack, Item.TooltipContext context,
      List<Text> tooltip, TooltipType type) {
    tooltip.add(Text.literal("Clic derecho para leer").formatted(Formatting.GRAY));
  }
}
