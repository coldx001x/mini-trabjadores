package mw;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class WorkerScreen extends HandledScreen<WorkerScreenHandler> {
  public WorkerScreen(WorkerScreenHandler handler, PlayerInventory inv, Text title) {
    super(handler, inv, title);
    backgroundWidth = 176;
    backgroundHeight = 236;
    playerInventoryTitleY = 143;
  }

  private ButtonWidget mode;

  @Override protected void init() {
    super.init();
    if (handler.worker == null || !handler.worker.job().equals("minero")) return;
    mode = addDrawableChild(ButtonWidget.builder(label(),
        b -> client.interactionManager.clickButton(handler.syncId, 0))
        .dimensions(x + 84, y + 69, 86, 14).build());
  }

  private Text label() {
    return Text.literal(handler.worker.oresOnly() ? "Solo minerales" : "Excavar todo");
  }

  @Override protected void handledScreenTick() {
    if (mode != null) mode.setMessage(label());
  }

  @Override protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
    c.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF000000);
    c.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFFC6C6C6);
    for (Slot s : handler.slots) {
      int sx = x + s.x, sy = y + s.y;
      c.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFFFFFFFF);
      c.fill(sx - 1, sy - 1, sx + 16, sy + 16, 0xFF373737);
      c.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
    }
    c.fill(x + 28, y + 17, x + 80, y + 71, 0xFF000000);
    if (handler.worker != null)
      InventoryScreen.drawEntity(c, x + 28, y + 17, x + 80, y + 71, 45, 0.0625f,
          mouseX, mouseY, handler.worker);
  }

  @Override protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
    super.drawForeground(c, mouseX, mouseY);
    c.drawText(textRenderer, "< Herramienta", 86, 20, 0x404040, false);
    c.drawText(textRenderer, "< Comida", 86, 58, 0x404040, false);
    if (handler.worker != null)
      c.drawText(textRenderer, "Vida: " + (int) Math.ceil(handler.worker.getHealth() / 2) + " / "
          + (int) (handler.worker.getMaxHealth() / 2), 86, 34, 0xA01818, false);
  }

  @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
    super.render(c, mouseX, mouseY, delta);
    drawMouseoverTooltip(c, mouseX, mouseY);
  }
}
