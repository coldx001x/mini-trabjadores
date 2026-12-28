package mw;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class Client implements ClientModInitializer {
  @Override public void onInitializeClient() {
    HandledScreens.register(Mod.SCREEN, WorkerScreen::new);
    Mod.TYPES.values().forEach(type -> EntityRendererRegistry.register(type, WorkerRenderer::new));
  }
}
