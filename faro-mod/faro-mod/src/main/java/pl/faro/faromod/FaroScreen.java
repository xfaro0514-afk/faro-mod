package pl.faro.faromod;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class FaroScreen extends Screen {

	private static final int FPS = 12;
	private static final int VIDEO_W = 320;
	private static final int VIDEO_H = 180;
	private static final Identifier TEXTURE_ID = Identifier.fromNamespaceAndPath("faro", "video");

	private final Screen parent;
	private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("faro");
	private final Path framesDir = dir.resolve("frames");
	private final Path audioFile = dir.resolve("audio.wav");

	private int frameCount;
	private boolean ready;
	private boolean playing;
	private Clip clip;
	private DynamicTexture texture;
	private int shownFrame = -1;
	private Button playButton;
	private String error;

	public FaroScreen(Screen parent) {
		super(Component.literal("Faro"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		prepare();

		int centerX = this.width / 2;
		int bottom = this.height - 52;

		this.playButton = this.addRenderableWidget(Button.builder(Component.literal("Odtwórz"), button -> togglePlay())
				.bounds(centerX - 102, bottom, 100, 20)
				.build());
		this.playButton.active = this.ready;

		this.addRenderableWidget(Button.builder(Component.literal("Wróć"), button -> this.onClose())
				.bounds(centerX + 2, bottom, 100, 20)
				.build());
	}

	private void prepare() {
		if (this.ready) {
			return;
		}
		try {
			if (!Files.isDirectory(this.framesDir) || !Files.exists(this.audioFile)) {
				this.error = "Brak plików filmu w: " + this.dir;
				return;
			}
			try (Stream<Path> files = Files.list(this.framesDir)) {
				this.frameCount = (int) files.filter(p -> p.getFileName().toString().endsWith(".png")).count();
			}
			if (this.frameCount == 0) {
				this.error = "Folder frames jest pusty";
				return;
			}
			this.clip = AudioSystem.getClip();
			this.clip.open(AudioSystem.getAudioInputStream(this.audioFile.toFile()));

			this.texture = new DynamicTexture(() -> "faro_video", new NativeImage(VIDEO_W, VIDEO_H, true));
			Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, this.texture);
			this.ready = true;
		} catch (Exception e) {
			this.error = "Błąd: " + e.getMessage();
		}
	}

	private void togglePlay() {
		if (!this.ready) {
			return;
		}
		if (this.playing) {
			this.clip.stop();
			this.playing = false;
			this.playButton.setMessage(Component.literal("Odtwórz"));
		} else {
			if (this.clip.getFramePosition() >= this.clip.getFrameLength()) {
				this.clip.setFramePosition(0);
			}
			this.clip.start();
			this.playing = true;
			this.playButton.setMessage(Component.literal("Pauza"));
		}
	}

	private void showFrame(int index) {
		if (index == this.shownFrame || index < 0 || index >= this.frameCount) {
			return;
		}
		Path file = this.framesDir.resolve(String.format("%05d.png", index + 1));
		try (InputStream in = Files.newInputStream(file); NativeImage image = NativeImage.read(in)) {
			if (image.getWidth() == VIDEO_W && image.getHeight() == VIDEO_H) {
				this.texture.getPixels().copyFrom(image);
				this.texture.upload();
				this.shownFrame = index;
			}
		} catch (Exception ignored) {
			this.shownFrame = index;
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);

		if (!this.ready) {
			graphics.drawCenteredString(this.font, Component.literal(this.error == null ? "Ładowanie..." : this.error), this.width / 2, this.height / 2 - 10, 0xFFFF5555);
			graphics.drawCenteredString(this.font, Component.literal("Uruchom przygotuj.bat z plikiem wideo"), this.width / 2, this.height / 2 + 4, 0xFFAAAAAA);
			return;
		}

		long micros = this.clip.getMicrosecondPosition();
		int frame = (int) (micros * FPS / 1_000_000L);
		if (frame >= this.frameCount) {
			frame = this.frameCount - 1;
			if (this.playing) {
				this.clip.stop();
				this.playing = false;
				this.playButton.setMessage(Component.literal("Odtwórz"));
			}
		}
		showFrame(frame);

		int maxW = this.width - 40;
		int maxH = this.height - 90;
		int drawW = Math.min(maxW, maxH * 16 / 9);
		int drawH = drawW * 9 / 16;
		int x = (this.width - drawW) / 2;
		int y = 30 + (maxH - drawH) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_ID, x, y, 0f, 0f, drawW, drawH, VIDEO_W, VIDEO_H, VIDEO_W, VIDEO_H);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		cleanup();
		this.minecraft.setScreen(this.parent);
	}

	@Override
	public void removed() {
		cleanup();
	}

	private void cleanup() {
		if (this.clip != null) {
			this.clip.stop();
			this.clip.close();
			this.clip = null;
		}
		if (this.texture != null) {
			Minecraft.getInstance().getTextureManager().release(TEXTURE_ID);
			this.texture = null;
		}
		this.ready = false;
		this.playing = false;
	}
}
