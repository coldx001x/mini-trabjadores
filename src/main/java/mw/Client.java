package mw;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class Client implements ClientModInitializer {
  @Override public void onInitializeClient() {
    Mod.TYPES.values().forEach(type -> EntityRendererRegistry.register(type, WorkerRenderer::new));
  }
}
