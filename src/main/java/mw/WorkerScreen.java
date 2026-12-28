package mw;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class WorkerScreen extends HandledScreen<WorkerScreenHandler> {
  private static final Identifier HEART_BG = Identifier.ofVanilla("hud/heart/container");
  private static final Identifier HEART = Identifier.ofVanilla("hud/heart/full");
  private static final Identifier HALF = Identifier.ofVanilla("hud/heart/half");

  // siluetas de 14x14 para los espacios vacíos
  private static final String[] PICK = {"..............","....######....","..##########..",".###....#####.",
      ".#.......####.","........#####.",".......###.##.","......###..##.",".....###....#.","....###.......",
      "...###........","..###.........",".###..........",".##..........."};
  private static final String[] HOE = {"..............",".....#####....","....#######...","....##...###..",
      ".........###..","........###...",".......###....","......###.....",".....###......","....###.......",
      "...###........","..###.........",".###..........",".##..........."};
  private static final String[] AXE = {"..............","......###.....",".....#####....","....#######...",
      "....########..","....########..",".....###.###..","......###..#..",".....###......","....###.......",
      "...###........","..###.........",".###..........",".##..........."};
  private static final String[] APPLE = {"..............",".......##.....","......##......","...###.#.###..",
      "..##########..",".############.",".############.",".############.",".############.",".############.",
      "..##########..","..##########..","...###..###...",".............."};

  private static final String[] SHOVEL = {"..............",".........###..","........#####.",".......######.",
      ".......#####..","......#####...",".......###....",".....###......","....###.......","...###........",
      "..###.........",".###..........",".##...........",".............."};
  private static final String[] BONE = {"..............","..........##..",".........####.","........#####.",
      "........###...",".......###....","......###.....",".....###......","....###.......","..#####.......",
      ".#####........",".####.........","..##..........",".............."};
  private ButtonWidget mode;

  private Filters.Entry[] filters() { return Filters.of(job()); }

  private int filterAt(double mouseX, double mouseY) {
    for (int i = 0; i < filters().length; i++) {
      int fx = x + backgroundWidth + 6 + i % 2 * 20, fy = y + 18 + i / 2 * 20;
      if (mouseX >= fx && mouseX < fx + 18 && mouseY >= fy && mouseY < fy + 18) return i;
    }
    return -1;
  }

  @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
    int i = filterAt(mouseX, mouseY);
    if (i >= 0) {
      client.interactionManager.clickButton(handler.syncId, 10 + i);
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
    return filterAt(mouseX, mouseY) >= 0 || super.mouseReleased(mouseX, mouseY, button);
  }

  public WorkerScreen(WorkerScreenHandler handler, PlayerInventory inv, Text title) {
    super(handler, inv, title);
    backgroundWidth = 176;
    backgroundHeight = 236;
    playerInventoryTitleY = 143;
  }

  @Override protected void init() {
    super.init();
    mode = null;
    if (handler.worker == null || !handler.worker.job().equals("minero")) return;
    mode = addDrawableChild(ButtonWidget.builder(modeText(),
        b -> client.interactionManager.clickButton(handler.syncId, 0))
        .dimensions(x + 84, y + 69, 86, 14).build());
  }

  private Text modeText() {
    return Text.literal(handler.worker.oresOnly() ? "Solo minerales" : "Excavar todo");
  }

  @Override protected void handledScreenTick() {
    if (mode != null) mode.setMessage(modeText());
  }

  private String job() { return handler.worker == null ? "minero" : handler.worker.job(); }

  /** Marco hundido de estilo vanilla. */
  private void sunken(DrawContext c, int x1, int y1, int x2, int y2, int fill) {
    c.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFFFFFFFF);
    c.fill(x1 - 1, y1 - 1, x2, y2, 0xFF555555);
    c.fill(x1, y1, x2, y2, fill);
  }

  @Override protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
    c.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF000000);
    c.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFF555555);
    c.fill(x + 1, y + 1, x + backgroundWidth - 3, y + backgroundHeight - 3, 0xFFFFFFFF);
    c.fill(x + 3, y + 3, x + backgroundWidth - 3, y + backgroundHeight - 3, 0xFFC6C6C6);
    for (Slot s : handler.slots) if (s.isEnabled()) sunken(c, x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF8B8B8B);

    String[] toolShape = switch (job()) { case "granjero" -> HOE; case "lenador" -> AXE; default -> PICK; };
    if (!handler.slots.get(0).hasStack()) ghost(c, toolShape, x + 9, y + 19);
    if (!handler.slots.get(1).hasStack()) ghost(c, APPLE, x + 9, y + 55);

    if (job().equals("minero") && !handler.slots.get(29).hasStack()) ghost(c, SHOVEL, x + 9, y + 37);
    if (job().equals("granjero") && !handler.slots.get(30).hasStack()) ghost(c, BONE, x + 9, y + 37);

    // apartado de filtros, a la derecha del menú
    if (filters().length > 0 && handler.worker != null) {
      int px = x + backgroundWidth + 2, h = 22 + (filters().length + 1) / 2 * 20;
      c.fill(px, y, px + 46, y + h, 0xFF000000);
      c.fill(px + 1, y + 1, px + 45, y + h - 1, 0xFFC6C6C6);
      c.drawText(textRenderer, "Filtro", px + 8, y + 6, 0x404040, false);
      for (int i = 0; i < filters().length; i++) {
        int fx = px + 4 + i % 2 * 20, fy = y + 18 + i / 2 * 20;
        boolean on = handler.worker.allows(i);
        sunken(c, fx + 1, fy + 1, fx + 17, fy + 17, on ? 0xFF6FAF5A : 0xFF7A4A4A);
        c.drawItem(new ItemStack(filters()[i].icon()), fx + 1, fy + 1);
      }
    }

    // visor con degradado y resplandor del color del oficio
    int glow = switch (job()) { case "granjero" -> 0x7AA84A; case "lenador" -> 0xA8442A; default -> 0x4A78A8; };
    sunken(c, x + 28, y + 18, x + 80, y + 70, 0xFF1E1E1E);
    c.fillGradient(x + 28, y + 18, x + 80, y + 70, 0xFF1E1E1E, 0xFF2D2D2D);
    c.fillGradient(x + 28, y + 40, x + 80, y + 70, glow, 0x88000000 | glow);
    if (handler.worker == null) return;
    InventoryScreen.drawEntity(c, x + 28, y + 18, x + 80, y + 70, 40, 0.0625f,
        mouseX, mouseY, handler.worker);

    // panel de estado
    sunken(c, x + 85, y + 18, x + 169, y + 67, 0xFFB4B4B4);
    int hp = (int) Math.ceil(handler.worker.getHealth());
    for (int i = 0; i < 20; i++) {
      int hx = x + 86 + i % 10 * 8, hy = y + 20 + i / 10 * 9;
      c.drawGuiTexture(HEART_BG, hx, hy, 9, 9);
      if (hp >= i * 2 + 2) c.drawGuiTexture(HEART, hx, hy, 9, 9);
      else if (hp == i * 2 + 1) c.drawGuiTexture(HALF, hx, hy, 9, 9);
    }
    c.drawItem(statusIcon(), x + 88, y + 38);
    c.drawText(textRenderer, status(), x + 107, y + 42, 0x303030, false);
    c.drawItem(new ItemStack(Items.COMPASS), x + 88, y + 51);
    c.drawText(textRenderer, "8 m", x + 107, y + 55, 0x303030, false);
  }

  private void ghost(DrawContext c, String[] shape, int gx, int gy) {
    for (int j = 0; j < shape.length; j++)
      for (int i = 0; i < shape[j].length(); i++)
        if (shape[j].charAt(i) == '#') c.fill(gx + i, gy + j, gx + i + 1, gy + j + 1, 0x99373737);
  }

  private String status() {
    ItemStack tool = handler.slots.get(0).getStack();
    if (tool.isEmpty() || !handler.worker.isTool(tool)) return "Sin equipo";
    if (handler.worker.isWorking())
      return switch (job()) { case "granjero" -> "Cultivando"; case "lenador" -> "Talando"; default -> "Minando"; };
    if (handler.worker.getHealth() < handler.worker.getMaxHealth() && handler.slots.get(1).hasStack())
      return "Curándose";
    boolean free = false;
    for (int i = 2; i < 29; i++) free |= !handler.slots.get(i).hasStack();
    return free ? "Esperando" : "Lleno";
  }

  private ItemStack statusIcon() {
    return switch (status()) {
      case "Sin equipo" -> new ItemStack(Items.BARRIER);
      case "Curándose" -> handler.slots.get(1).getStack();
      case "Lleno" -> new ItemStack(Items.CHEST);
      case "Esperando" -> new ItemStack(Items.CLOCK);
      default -> handler.slots.get(0).getStack();
    };
  }

  private void tip(DrawContext c, String text, int mouseX, int mouseY) {
    c.drawTooltip(textRenderer, Text.literal(text), mouseX, mouseY);
  }

  @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
    super.render(c, mouseX, mouseY, delta);
    drawMouseoverTooltip(c, mouseX, mouseY);
    if (handler.getCursorStack().isEmpty()) {
      if (!handler.slots.get(0).hasStack() && isPointWithinBounds(8, 18, 16, 16, mouseX, mouseY))
        tip(c, "Herramienta de trabajo", mouseX, mouseY);
      if (!handler.slots.get(1).hasStack() && isPointWithinBounds(8, 54, 16, 16, mouseX, mouseY))
        tip(c, "Comida (curación)", mouseX, mouseY);
    }
    if (handler.worker == null) return;
    int f = filterAt(mouseX, mouseY);
    if (f >= 0) tip(c, filters()[f].name() + (handler.worker.allows(f) ? ": SÍ" : ": NO"), mouseX, mouseY);
    if (job().equals("minero") && !handler.slots.get(29).hasStack()
        && isPointWithinBounds(8, 36, 16, 16, mouseX, mouseY)) tip(c, "Pala", mouseX, mouseY);
    if (job().equals("granjero") && !handler.slots.get(30).hasStack()
        && isPointWithinBounds(8, 36, 16, 16, mouseX, mouseY)) tip(c, "Polvo de hueso", mouseX, mouseY);
    if (isPointWithinBounds(86, 20, 81, 18, mouseX, mouseY))
      tip(c, (int) Math.ceil(handler.worker.getHealth() / 2) + " / "
          + (int) (handler.worker.getMaxHealth() / 2) + " corazones", mouseX, mouseY);
    if (isPointWithinBounds(88, 51, 40, 16, mouseX, mouseY))
      tip(c, "Radio de trabajo", mouseX, mouseY);
  }
}
