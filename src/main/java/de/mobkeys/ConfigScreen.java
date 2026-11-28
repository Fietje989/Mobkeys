package de.mobkeys;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Menue: pro Slot Mob und Anzahl einstellen. */
public class ConfigScreen extends Screen {
	private static final int ROW_HEIGHT = 26;
	private static final int TOP = 48;

	public ConfigScreen() {
		super(Text.translatable("mobkeys.screen.title"));
	}

	private int left() {
		return this.width / 2 - 155;
	}

	@Override
	protected void init() {
		MobConfig cfg = MobConfig.get();
		int left = left();

		for (int i = 0; i < MobConfig.SLOT_COUNT; i++) {
			final MobConfig.Slot slot = cfg.slots.get(i);
			final int y = TOP + i * ROW_HEIGHT;

			final TextFieldWidget mobField = new TextFieldWidget(this.textRenderer, left + 62, y, 130, 20, Text.translatable("mobkeys.field.mob"));
			mobField.setMaxLength(64);
			mobField.setText(slot.mob);
			mobField.setEditableColor(MobList.isValid(slot.mob) ? 0xE0E0E0 : 0xFF5555);
			mobField.setChangedListener(text -> {
				slot.mob = text.trim();
				mobField.setEditableColor(MobList.isValid(text) ? 0xE0E0E0 : 0xFF5555);
			});

			final TextFieldWidget countField = new TextFieldWidget(this.textRenderer, left + 218, y, 36, 20, Text.translatable("mobkeys.field.count"));
			countField.setMaxLength(3);
			countField.setTextPredicate(text -> text.matches("\\d{0,3}"));
			countField.setText(String.valueOf(slot.count));
			countField.setChangedListener(text -> {
				try {
					int value = Integer.parseInt(text);
					slot.count = Math.max(1, Math.min(MobConfig.MAX_COUNT, value));
				} catch (NumberFormatException ignored) {
					// leeres Feld: alten Wert behalten
				}
			});

			this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> mobField.setText(MobList.cycle(mobField.getText(), -1)))
				.dimensions(left + 40, y, 20, 20).build());
			this.addDrawableChild(mobField);
			this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> mobField.setText(MobList.cycle(mobField.getText(), 1)))
				.dimensions(left + 194, y, 20, 20).build());
			this.addDrawableChild(countField);
			this.addDrawableChild(ButtonWidget.builder(Text.translatable("mobkeys.screen.test"), button -> {
				if (this.client != null) {
					this.client.setScreen(null);
				}
				Spawner.spawn(slot.mob, slot.count);
			}).dimensions(left + 258, y, 52, 20).build());
		}

		int bottom = TOP + MobConfig.SLOT_COUNT * ROW_HEIGHT + 6;
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("mobkeys.screen.keys"), button -> {
			if (this.client != null) {
				MobConfig.get().save();
				this.client.setScreen(new KeybindsScreen(this, this.client.options));
			}
		}).dimensions(this.width / 2 - 155, bottom, 150, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> this.close())
			.dimensions(this.width / 2 + 5, bottom, 150, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("mobkeys.screen.hint"), this.width / 2, 28, 0xA0A0A0);
		for (int i = 0; i < MobConfig.SLOT_COUNT; i++) {
			context.drawTextWithShadow(this.textRenderer, Text.translatable("mobkeys.screen.slot", i + 1), left(), TOP + i * ROW_HEIGHT + 6, 0xFFFFFF);
		}
	}

	@Override
	public void removed() {
		MobConfig.get().save();
		super.removed();
	}
}
