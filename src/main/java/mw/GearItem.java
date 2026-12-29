package mw;

import java.util.List;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class GearItem extends Item {
  private final String[] lines;
  public GearItem(String... lines) {
    super(new Item.Settings().maxCount(1));
    this.lines = lines;
  }
  @Override public void appendTooltip(ItemStack stack, Item.TooltipContext context,
      List<Text> tooltip, TooltipType type) {
    for (int i = 0; i < lines.length; i++)
      tooltip.add(Text.literal(lines[i]).formatted(i == 0 ? Formatting.GOLD : Formatting.GRAY));
  }
}
