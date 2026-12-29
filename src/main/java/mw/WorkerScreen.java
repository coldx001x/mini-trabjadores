package mw;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class WorkerScreen extends HandledScreen<WorkerScreenHandler> {
  private static final Identifier HEART_BG = Identifier.ofVanilla("hud/heart/container");
  private static final Identifier HEART = Identifier.ofVanilla("hud/heart/full");
  private static final Identifier HALF = Identifier.ofVanilla("hud/heart/half");
  private static final String[] TABS = {"Info", "Objetos", "Trabajo", "Ajustes"};
  private static final String[] STATUS = {"Esperando", "Trabajando", "Sin herramienta", "Inventario lleno",
      "Regresando", "Vaciando", "En pausa"};
  private static final String[] GEAR = {"Mochila: +18 espacios", "Botas: más velocidad",
      "Casco: menos daño", "Guantes: trabaja más rápido", "Amuleto: +4 de radio"};

  private String shown = "";

  public WorkerScreen(WorkerScreenHandler handler, PlayerInventory inv, Text title) {
    super(handler, inv, title);
    backgroundWidth = 176;
    backgroundHeight = 210;
  }

  private WorkerEntity w() { return handler.worker; }

  private void button(int bx, int by, int bw, String label, int id) {
    addDrawableChild(ButtonWidget.builder(Text.literal(label),
        b -> client.interactionManager.clickButton(handler.syncId, id))
        .dimensions(x + bx, y + by, bw, 18).build());
  }

  private String modeName() {
    String[] names = switch (w().job()) {
      case "minero" -> new String[] {"Solo minerales", "Excavar todo", "Túnel"};
      case "granjero" -> new String[] {"Cultivo completo", "Solo cosechar"};
      default -> new String[] {"Talar y replantar", "Solo talar"};
    };
    return names[w().mode() % names.length];
  }

  /** Cambia cuando hay que volver a crear los botones. */
  private String state() {
    if (w() == null) return "";
    return handler.tab + ":" + w().mode() + w().baseRadius() + ":" + w().digDown() + ":" + w().digUp()
        + w().flag(1) + w().flag(2) + w().flag(4) + w().links() + ":" + w().extraSlots() + handler.page;
  }

  @Override protected void init() {
    super.init();
    shown = state();
    if (w() == null) return;
    for (int i = 0; i < 4; i++) {
      final int tab = i;
      ButtonWidget b = addDrawableChild(ButtonWidget.builder(Text.literal(TABS[i]), btn -> {
        handler.tab = tab;
        clearAndInit();
      }).dimensions(x + 4 + i * 42, y + 16, 42, 16).build());
      b.active = handler.tab != i;
    }
    if (handler.tab == 0) {
      button(8, 132, 78, w().flag(1) ? "Trabajar" : "Pausar", 6);
      button(90, 132, 78, "Vaciar", 7);
      button(8, 154, 78, "Volver", 8);
      button(90, 154, 78, "Recoger", 9);
    } else if (handler.tab == 1 && w().extraSlots() > 0) {
      addDrawableChild(ButtonWidget.builder(Text.literal("Pág. " + (handler.page + 1) + "/2"), b -> {
        handler.page = 1 - handler.page;
        clearAndInit();
      }).dimensions(x + 124, y + 113, 44, 12).build());
    } else if (handler.tab == 2) {
      button(8, 36, 160, "Modo: " + modeName(), 0);
      button(8, 56, 160, "Radio: " + w().baseRadius() + " bloques", 1);
      if (w().job().equals("minero")) {
        button(8, 76, 18, "-", 2);
        button(68, 76, 18, "+", 3);
        button(90, 76, 18, "-", 4);
        button(150, 76, 18, "+", 5);
      }
    } else if (handler.tab == 3) {
      button(8, 36, 160, "Protección: " + (w().flag(2) ? "NO" : "SÍ"), 30);
      button(8, 56, 160, "Vaciar solo: " + (w().flag(4) ? "NO" : "SÍ"), 31);
      button(8, 76, 160, "Desvincular cofre", 32);
      button(8, 96, 160, "Borrar zona", 33);
    }
  }

  @Override protected void handledScreenTick() {
    if (!state().equals(shown)) clearAndInit();
  }

  private void sunken(DrawContext c, int x1, int y1, int x2, int y2, int fill) {
    c.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFFFFFFFF);
    c.fill(x1 - 1, y1 - 1, x2, y2, 0xFF555555);
    c.fill(x1, y1, x2, y2, fill);
  }

  private int filterAt(double mouseX, double mouseY) {
    if (handler.tab != 2 || w() == null) return -1;
    for (int i = 0; i < Filters.of(w().job()).length; i++) {
      int fx = x + 16 + i % 7 * 21, fy = y + 112 + i / 7 * 21;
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

  private void text(DrawContext c, String s, int tx, int ty) {
    c.drawText(textRenderer, s, x + tx, y + ty, 0x303030, false);
  }

  @Override protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
    c.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF000000);
    c.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFF555555);
    c.fill(x + 1, y + 1, x + backgroundWidth - 3, y + backgroundHeight - 3, 0xFFFFFFFF);
    c.fill(x + 3, y + 3, x + backgroundWidth - 3, y + backgroundHeight - 3, 0xFFC6C6C6);
    for (Slot s : handler.slots)
      if (s.isEnabled()) sunken(c, x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF8B8B8B);
    if (w() == null) return;
    if (handler.tab == 0) {
      sunken(c, x + 9, y + 37, x + 69, y + 126, 0xFF232323);
      InventoryScreen.drawEntity(c, x + 9, y + 37, x + 69, y + 126, 55, 0.0625f, mouseX, mouseY, w());
      text(c, "Nivel " + w().level(), 76, 38);
      int lv = w().level(), from = WorkerEntity.LEVEL_XP[lv - 1];
      int to = lv < 5 ? WorkerEntity.LEVEL_XP[lv] : from;
      int fill = lv >= 5 ? 90 : 90 * (w().xp() - from) / (to - from);
      sunken(c, x + 77, y + 49, x + 167, y + 54, 0xFF333333);
      c.fill(x + 77, y + 49, x + 77 + fill, y + 54, 0xFF7FCC19);
      text(c, lv >= 5 ? "XP máxima" : "XP " + w().xp() + " / " + to, 76, 58);
      int hp = (int) Math.ceil(w().getHealth());
      for (int i = 0; i < 20; i++) {
        int hx = x + 76 + i % 10 * 9, hy = y + 70 + i / 10 * 10;
        c.drawGuiTexture(HEART_BG, hx, hy, 9, 9);
        if (hp >= i * 2 + 2) c.drawGuiTexture(HEART, hx, hy, 9, 9);
        else if (hp == i * 2 + 1) c.drawGuiTexture(HALF, hx, hy, 9, 9);
      }
      text(c, STATUS[w().status() % STATUS.length], 76, 94);
      text(c, (w().links() & 1) != 0 ? "Cofre: sí" : "Cofre: no", 76, 106);
      text(c, (w().links() & 2) != 0 ? "Zona: marcada" : "Zona: radio " + w().radius(), 76, 118);
    } else if (handler.tab == 1) {
      text(c, "Almacén: " + (27 + w().extraSlots()), 66, 116);
      text(c, "Inventario", 8, 116);
    } else if (handler.tab == 2) {
      if (w().job().equals("minero")) {
        text(c, "Abajo " + w().digDown(), 28, 81);
        text(c, "Arriba " + w().digUp(), 109, 81);
      }
      text(c, "Elige qué recoger:", 8, 100);
      Filters.Entry[] list = Filters.of(w().job());
      for (int i = 0; i < list.length; i++) {
        int fx = x + 16 + i % 7 * 21, fy = y + 112 + i / 7 * 21;
        sunken(c, fx + 1, fy + 1, fx + 17, fy + 17, w().allows(i) ? 0xFF6FAF5A : 0xFF8A4A4A);
        c.drawItem(new ItemStack(list[i].icon()), fx + 1, fy + 1);
      }
    } else {
      text(c, "Usa la Vara de capataz:", 8, 124);
      text(c, "Agachado + clic en un cofre", 8, 138);
      text(c, "Clic en 2 esquinas = zona", 8, 150);
      text(c, "Clic en el ayudante = asignar", 8, 162);
      text(c, "Nivel 2: rapidez  3: extra", 8, 178);
      text(c, "4: +9 huecos  5: se cura", 8, 190);
    }
  }

  @Override protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
    c.drawText(textRenderer, title, 8, 6, 0x404040, false);
  }

  @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
    super.render(c, mouseX, mouseY, delta);
    drawMouseoverTooltip(c, mouseX, mouseY);
    if (w() == null) return;
    int f = filterAt(mouseX, mouseY);
    if (f >= 0) c.drawTooltip(textRenderer, Text.literal(Filters.of(w().job())[f].name()
        + (w().allows(f) ? ": SÍ" : ": NO")), mouseX, mouseY);
    if (focusedSlot == null || focusedSlot.hasStack() || !handler.getCursorStack().isEmpty()) return;
    int id = focusedSlot.id;
    String tip = id == 0 ? "Herramienta" : id == 1 ? "Comida" : id == 29 ? "Pala"
        : id == 30 ? "Polvo de hueso" : id >= 58 && id < 63 ? GEAR[id - 58] : null;
    if (tip != null) c.drawTooltip(textRenderer, Text.literal(tip), mouseX, mouseY);
  }
}
