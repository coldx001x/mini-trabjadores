package mw;

import java.util.Arrays;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class Client implements ClientModInitializer {
  @Override public void onInitializeClient() {
    BookItem.open = () -> MinecraftClient.getInstance().setScreen(new BookScreen(new BookScreen.Contents(
        Arrays.stream(BookItem.PAGES).map(p -> (Text) Text.literal(p)).toList())));
    HandledScreens.register(Mod.SCREEN, WorkerScreen::new);
    Mod.TYPES.forEach((job, type) -> {
      for (String key : new String[] {job, job + "_b"})
        EntityModelLayerRegistry.registerModelLayer(WorkerModels.layer(key), () -> WorkerModels.create(key));
      EntityRendererRegistry.register(type, ctx -> new WorkerRenderer(ctx, job));
    });
  }
}
