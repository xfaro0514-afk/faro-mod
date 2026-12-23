package pl.faro.faromod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class FaroMod implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof PauseScreen) {
				Button faro = Button.builder(Component.literal("Faro"), button -> client.setScreen(new FaroScreen(screen)))
						.bounds(scaledWidth / 2 - 100, scaledHeight - 28, 200, 20)
						.build();
				Screens.getButtons(screen).add(faro);
			}
		});
	}
}
