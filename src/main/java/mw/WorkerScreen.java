package mw;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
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

  private record Btn(int x, int y, int w, int h, String label, Item icon, boolean on, Runnable run) {}
  private final List<Btn> buttons = new ArrayList<>();

  private void button(int bx, int by, int bw, String label, Item icon, boolean on, int id) {
    buttons.add(new Btn(bx, by, bw, 18, label, icon, on,
        () -> client.interactionManager.clickButton(handler.syncId, id)));
  }

  private int accent() {
    return switch (w() == null ? "" : w().job()) {
      case "granjero" -> 0xFF4E7D32; case "lenador" -> 0xFF8E3B2A; default -> 0xFF2F5F86; };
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
        + w().flag(1) + w().flag(2) + w().flag(4) + w().links() + w().classicSkin() + ":" + w().extraSlots() + handler.page;
  }

  @Override protected void init() {
    super.init();
    shown = state();
    buttons.clear();
    if (w() == null) return;
    Item[] icons = {Items.PLAYER_HEAD, Items.CHEST, Items.IRON_PICKAXE, Items.COMPARATOR};
    for (int i = 0; i < 4; i++) {
      final int tab = i;
      buttons.add(new Btn(6 + i * 41, 17, 40, 17, "", icons[i], handler.tab == i, () -> {
        handler.tab = tab;
        clearAndInit();
      }));
    }
    if (handler.tab == 0) {
      boolean paused = w().flag(1);
      button(8, 132, 78, paused ? "Trabajar" : "Pausar", paused ? Items.LIME_DYE : Items.CLOCK, paused, 6);
      button(90, 132, 78, "Vaciar", Items.CHEST, false, 7);
      button(8, 154, 78, "Volver", Items.COMPASS, false, 8);
      button(90, 154, 78, "Recoger", Items.LEAD, false, 9);
    } else if (handler.tab == 1 && w().extraSlots() > 0) {
      buttons.add(new Btn(124, 113, 44, 13, "Pág. " + (handler.page + 1), null, false, () -> {
        handler.page = 1 - handler.page;
        clearAndInit();
      }));
    } else if (handler.tab == 2) {
      button(8, 38, 160, modeName(), Items.WRITABLE_BOOK, false, 0);
      button(8, 58, 160, "Radio: " + w().baseRadius() + " bloques", Items.COMPASS, false, 1);
      if (w().job().equals("minero")) {
        button(8, 78, 18, "-", null, false, 2);
        button(68, 78, 18, "+", null, false, 3);
        button(90, 78, 18, "-", null, false, 4);
        button(150, 78, 18, "+", null, false, 5);
      }
    } else if (handler.tab == 3) {
      button(8, 40, 160, "Protección: " + (w().flag(2) ? "NO" : "SÍ"), Items.SHIELD, !w().flag(2), 30);
      button(8, 62, 160, "Vaciado automático: " + (w().flag(4) ? "NO" : "SÍ"), Items.HOPPER, !w().flag(4), 31);
      button(8, 84, 160, "Desvincular cofre", Items.CHEST, false, 32);
      button(8, 106, 160, "Borrar zona", Items.BARRIER, false, 33);
      button(8, 128, 160, "Skin: " + (w().classicSkin() ? "Clásica" : "Cubitos"), Items.LEATHER_CHESTPLATE, false, 34);
    }
  }

  private void drawButton(DrawContext c, Btn b, int mouseX, int mouseY) {
    int bx = x + b.x(), by = y + b.y(), bx2 = bx + b.w(), by2 = by + b.h();
    boolean over = mouseX >= bx && mouseX < bx2 && mouseY >= by && mouseY < by2;
    c.fill(bx, by, bx2, by2, 0xFF3B2A1A);
    c.fill(bx + 1, by + 1, bx2 - 1, by2 - 1, over ? 0xFFFFE9A8 : 0xFFF6E7C1);
    c.fill(bx + 2, by + 2, bx2 - 1, by2 - 1, over ? 0xFF9A7443 : 0xFF8A6A45);
    c.fill(bx + 2, by + 2, bx2 - 2, by2 - 2, b.on() ? accent() : over ? 0xFFD9B77E : 0xFFC9A46C);
    int color = b.on() ? 0xFFFFFF : 0x2B1B0E;
    if (b.label().isEmpty()) {
      if (b.icon() != null) c.drawItem(new ItemStack(b.icon()), bx + b.w() / 2 - 8, by + 1);
      return;
    }
    if (b.icon() != null) c.drawItem(new ItemStack(b.icon()), bx + 3, by + 1);
    int shift = b.icon() != null ? 8 : 0;
    c.drawText(textRenderer, b.label(), bx + shift + (b.w() - textRenderer.getWidth(b.label())) / 2,
        by + (b.h() - 8) / 2, color, false);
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
    for (Btn b : List.copyOf(buttons))
      if (button == 0 && mouseX >= x + b.x() && mouseX < x + b.x() + b.w()
          && mouseY >= y + b.y() && mouseY < y + b.y() + b.h()) {
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1f));
        b.run().run();
        return true;
      }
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
    int x2 = x + backgroundWidth, y2 = y + backgroundHeight;
    c.fill(x, y, x2, y2, 0xFF24170D);
    c.fill(x + 1, y + 1, x2 - 1, y2 - 1, 0xFF8B5E34);
    c.fill(x + 3, y + 3, x2 - 3, y2 - 3, 0xFF4A2F1A);
    c.fillGradient(x + 4, y + 4, x2 - 4, y2 - 4, 0xFFEBD9AE, 0xFFD6BD8A);
    c.fill(x + 4, y + 4, x2 - 4, y + 15, accent());
    c.fill(x + 4, y + 15, x2 - 4, y + 16, 0xFF4A2F1A);
    for (int cx : new int[] {x + 1, x2 - 4})
      for (int cy : new int[] {y + 1, y2 - 4}) c.fill(cx, cy, cx + 3, cy + 3, 0xFFE0B64C);
    for (Slot s : handler.slots)
      if (s.isEnabled()) sunken(c, x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFFA8906A);
    for (Btn b : buttons) drawButton(c, b, mouseX, mouseY);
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
        text(c, "Abajo " + w().digDown(), 28, 83);
        text(c, "Arriba " + w().digUp(), 109, 83);
      }
      text(c, "Elige qué recoger:", 8, 100);
      Filters.Entry[] list = Filters.of(w().job());
      for (int i = 0; i < list.length; i++) {
        int fx = x + 16 + i % 7 * 21, fy = y + 112 + i / 7 * 21;
        sunken(c, fx + 1, fy + 1, fx + 17, fy + 17, w().allows(i) ? 0xFF6FAF5A : 0xFF8A4A4A);
        c.drawItem(new ItemStack(list[i].icon()), fx + 1, fy + 1);
      }
    } else {
      text(c, (w().links() & 1) != 0 ? "Cofre vinculado" : "Sin cofre", 8, 152);
      text(c, (w().links() & 2) != 0 ? "Zona marcada" : "Zona por radio", 8, 166);
    }
  }

  @Override protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
    c.drawText(textRenderer, title, 8, 6, 0xFFFFFF, true);
  }

  @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
    super.render(c, mouseX, mouseY, delta);
    drawMouseoverTooltip(c, mouseX, mouseY);
    if (w() == null) return;
    for (int i = 0; i < 4 && i < buttons.size(); i++)
      if (isPointWithinBounds(6 + i * 41, 17, 40, 17, mouseX, mouseY))
        c.drawTooltip(textRenderer, Text.literal(TABS[i]), mouseX, mouseY);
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
