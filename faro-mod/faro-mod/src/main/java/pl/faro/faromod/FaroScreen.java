package pl.faro.faromod;

import java.net.URI;

import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FaroScreen extends Screen {

	private static final String VIDEO_URL = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

	private final Screen parent;

	public FaroScreen(Screen parent) {
		super(Component.literal("Faro"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		this.addRenderableWidget(Button.builder(Component.literal("Puść film"), button -> Util.getPlatform().openUri(URI.create(VIDEO_URL)))
				.bounds(centerX - 100, centerY - 10, 200, 20)
				.build());

		this.addRenderableWidget(Button.builder(Component.literal("Wróć"), button -> this.onClose())
				.bounds(centerX - 100, centerY + 18, 200, 20)
				.build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 50, 0xFFFFFFFF);
		graphics.drawCenteredString(this.font, Component.literal("Film otworzy się w przeglądarce"), this.width / 2, this.height / 2 - 35, 0xFFAAAAAA);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parent);
	}
}
