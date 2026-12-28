package mw;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class Client implements ClientModInitializer {
  @Override public void onInitializeClient() {
    HandledScreens.register(Mod.SCREEN, WorkerScreen::new);
    Mod.TYPES.forEach((job, type) -> {
      EntityModelLayerRegistry.registerModelLayer(WorkerModels.layer(job), () -> WorkerModels.create(job));
      EntityRendererRegistry.register(type, ctx -> new WorkerRenderer(ctx, job));
    });
  }
}
