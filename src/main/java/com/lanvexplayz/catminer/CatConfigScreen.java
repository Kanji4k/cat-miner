package com.lanvexplayz.catminer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Settings screen opened from Mod Menu. Each button cycles through its values and saves immediately. */
public class CatConfigScreen extends Screen {
	private static final float[] SCALES = {0.5f, 0.75f, 1.0f, 1.5f, 2.0f};
	private static final float[] SPEEDS = {0.5f, 1.0f, 1.5f, 2.0f};
	private static final int[] HOLDS = {4, 8, 12, 20};

	private final Screen parent;

	public CatConfigScreen(Screen parent) {
		super(Component.literal("Cat Miner"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int w = 220;
		int x = this.width / 2 - w / 2;
		int y = this.height / 6;
		int step = 24;

		add(x, y, w, () -> "Cat Miner: " + (CatConfig.enabled ? "ON" : "OFF"),
				() -> CatConfig.enabled = !CatConfig.enabled);
		add(x, y + step, w, () -> "Cat shows with: " + (CatConfig.trigger == CatConfig.Trigger.ALL_ITEMS ? "All items" : "Empty hand only"),
				() -> CatConfig.trigger = CatConfig.trigger == CatConfig.Trigger.ALL_ITEMS ? CatConfig.Trigger.EMPTY_HAND : CatConfig.Trigger.ALL_ITEMS);
		add(x, y + step * 2, w, () -> "Who becomes a cat: " + (CatConfig.who == CatConfig.Who.EVERYONE ? "Everyone" : "Only me"),
				() -> CatConfig.who = CatConfig.who == CatConfig.Who.EVERYONE ? CatConfig.Who.ONLY_ME : CatConfig.Who.EVERYONE);
		add(x, y + step * 3, w, () -> "Cat size: " + CatConfig.scale + "x",
				() -> CatConfig.scale = next(SCALES, CatConfig.scale));
		add(x, y + step * 4, w, () -> "Animation speed: " + CatConfig.speed + "x",
				() -> CatConfig.speed = next(SPEEDS, CatConfig.speed));
		add(x, y + step * 5, w, () -> "Stays after swing: " + CatConfig.holdTicks + " ticks",
				() -> CatConfig.holdTicks = next(HOLDS, CatConfig.holdTicks));

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
				.pos(x, this.height - 28).size(w, 20).build());
	}

	private void add(int x, int y, int w, java.util.function.Supplier<String> label, Runnable action) {
		this.addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
			action.run();
			CatConfig.save();
			b.setMessage(Component.literal(label.get()));
		}).pos(x, y).size(w, 20).build());
	}

	private static float next(float[] values, float current) {
		for (int i = 0; i < values.length; i++) {
			if (Math.abs(values[i] - current) < 0.001f) {
				return values[(i + 1) % values.length];
			}
		}
		return values[0];
	}

	private static int next(int[] values, int current) {
		for (int i = 0; i < values.length; i++) {
			if (values[i] == current) {
				return values[(i + 1) % values.length];
			}
		}
		return values[0];
	}

	@Override
	public void onClose() {
		CatConfig.save();
		Minecraft.getInstance().setScreen(this.parent);
	}
}
