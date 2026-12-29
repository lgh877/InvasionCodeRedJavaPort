package com.sweegy.invasioncodered.client.gui;

import net.minecraft.Util;
//? if <1.21.1 {
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
//?} else {

/*import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

*///?}

import net.minecraft.world.BossEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

import com.mojang.blaze3d.systems.RenderSystem;

public class CustomBossBar {
	public static Map<Integer, Supplier<CustomBossBar>> customBossBars = new HashMap<>();
	public static final int GASHSLIT_BOSSBAR_HEIGHT = 22;
	public static final int GASHSLIT_BOSSBAR_WIDTH = 190;
	public static final int GASHSLIT_BOSSBAR_OFFSET_Y = -6;
	public static final int GASHSLIT_BOSSBAR_INCREMENT = 23;
	public static final int GASHSLIT_TITLE_OFFSET_Y = -3;
	public static final float GASHSLIT_FONT_SCALE = 1.2F;
	public static final float GASHSLIT_FILL_RATIO = 0.83F;
    public static final int STONECUTTERMAN_BOSSBAR_HEIGHT = 16;
	public static final int STONECUTTERMAN_BOSSBAR_WIDTH = 194;
	public static final int STONECUTTERMAN_BOSSBAR_OFFSET_Y = 2;
	public static final int STONECUTTERMAN_BOSSBAR_INCREMENT = 27;
	public static final int STONECUTTERMAN_TITLE_OFFSET_Y = -10;
	public static final float STONECUTTERMAN_FONT_SCALE = 1.2F;
	public static final float STONECUTTERMAN_FILL_RATIO = 0.836F;
	static {

		Component gashslitTitle = Component.translatable(Util.makeDescriptionId("bossbar", ResourceLocation.tryParse("invasioncodered:gashslit_bossbar_first"))).
				withStyle(ChatFormatting.DARK_RED).
				append(Component.literal(" ")).
				append(Component.translatable(Util.makeDescriptionId("bossbar", ResourceLocation.tryParse("invasioncodered:gashslit_bossbar_second"))).
						withStyle(ChatFormatting.BLACK));

		customBossBars.put(1, () -> new CustomBossBar(
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_1.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                GASHSLIT_BOSSBAR_WIDTH,
                GASHSLIT_BOSSBAR_HEIGHT,
                GASHSLIT_BOSSBAR_OFFSET_Y,
                GASHSLIT_BOSSBAR_INCREMENT,
                gashslitTitle,
                GASHSLIT_TITLE_OFFSET_Y,
                GASHSLIT_FONT_SCALE,
                GASHSLIT_FILL_RATIO
        ));

		customBossBars.put(2, () -> new FadingAnimationCustomBossBar(
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_1.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_2.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                GASHSLIT_BOSSBAR_WIDTH,
                GASHSLIT_BOSSBAR_HEIGHT,
                GASHSLIT_BOSSBAR_OFFSET_Y,
                GASHSLIT_BOSSBAR_INCREMENT,
                gashslitTitle,
                GASHSLIT_TITLE_OFFSET_Y,
                GASHSLIT_FONT_SCALE,
                GASHSLIT_FILL_RATIO,
                40));

		customBossBars.put(3, () -> new FadingAnimationCustomBossBar(
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_2.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_death.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                GASHSLIT_BOSSBAR_WIDTH,
                GASHSLIT_BOSSBAR_HEIGHT,
                GASHSLIT_BOSSBAR_OFFSET_Y,
                GASHSLIT_BOSSBAR_INCREMENT,
                gashslitTitle,
                GASHSLIT_TITLE_OFFSET_Y,
                GASHSLIT_FONT_SCALE,
                GASHSLIT_FILL_RATIO,
                40));

		customBossBars.put(4, () -> new FadingAnimationWithVibrationCustomBossBar(
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_2.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_3.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                GASHSLIT_BOSSBAR_WIDTH,
                GASHSLIT_BOSSBAR_HEIGHT,
                GASHSLIT_BOSSBAR_OFFSET_Y,
                GASHSLIT_BOSSBAR_INCREMENT,
                gashslitTitle,
                GASHSLIT_TITLE_OFFSET_Y,
                GASHSLIT_FONT_SCALE,
                GASHSLIT_FILL_RATIO,
                40, 1));

		customBossBars.put(5, () -> new FadingAnimationCustomBossBar(
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_phase_3.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_death.png"),
                ResourceLocation.tryParse("invasioncodered:textures/screens/gashlit_bossbar_bars.png"),
                GASHSLIT_BOSSBAR_WIDTH,
                GASHSLIT_BOSSBAR_HEIGHT,
                GASHSLIT_BOSSBAR_OFFSET_Y,
                GASHSLIT_BOSSBAR_INCREMENT,
                gashslitTitle,
                GASHSLIT_TITLE_OFFSET_Y,
                GASHSLIT_FONT_SCALE,
                GASHSLIT_FILL_RATIO,
                40));
        Component stoneCutterManTitle = Component.translatable(Util.makeDescriptionId("bossbar", ResourceLocation.tryParse("invasioncodered:stonecutterman_bossbar"))).
                withStyle(ChatFormatting.GRAY);
        customBossBars.put(6, () -> new CustomBossBar(
                null,
                ResourceLocation.tryParse("invasioncodered:textures/screens/stonecutterman_bossbar.png"),
                STONECUTTERMAN_BOSSBAR_WIDTH,
                STONECUTTERMAN_BOSSBAR_HEIGHT,
                STONECUTTERMAN_BOSSBAR_OFFSET_Y,
                STONECUTTERMAN_BOSSBAR_INCREMENT,
                stoneCutterManTitle,
                STONECUTTERMAN_TITLE_OFFSET_Y,
                STONECUTTERMAN_FONT_SCALE,
                STONECUTTERMAN_FILL_RATIO
        ));
	}
	private final ResourceLocation baseTexture;
	private final ResourceLocation overlayTexture;
	private final boolean hasOverlay, hasTitle, hasBaseTexture;
	private final int barWidth, barHeight, baseOffsetY, verticalIncrement, titleOffsetY;
	private final Component customTitle;
	private final float fontScale, fillRatio;

	public CustomBossBar(ResourceLocation baseTexture,
			ResourceLocation overlayTexture,
			int barWidth,
			int barHeight,
			int baseOffsetY,
			int verticalIncrement,
			Component customTitle,
			int titleOffsetY,
			float fontScale,
			float fillRatio) {
		this.baseTexture = baseTexture;
		this.overlayTexture = overlayTexture;
		this.hasOverlay = overlayTexture != null;
		this.hasTitle = customTitle != null;
		this.hasBaseTexture = baseTexture != null;
		this.barWidth = barWidth;
		this.barHeight = barHeight;
		this.baseOffsetY = baseOffsetY;
		this.verticalIncrement = verticalIncrement;
		this.customTitle = customTitle;
		this.titleOffsetY = titleOffsetY;
		this.fontScale = fontScale;
		this.fillRatio = fillRatio;
	}

	public CustomBossBar(ResourceLocation baseTexture, ResourceLocation overlayTexture, int barWidth, int barHeight, int baseOffsetY, int verticalIncrement, float fillRatio) {
		this(baseTexture, overlayTexture, barWidth, barHeight, baseOffsetY, verticalIncrement, null, 0, 1.0F, fillRatio);
	}

	public ResourceLocation getBaseTexture() {
		return baseTexture;
	}

	public ResourceLocation getOverlayTexture() {
		return overlayTexture;
	}

	public boolean hasOverlay() {
		return hasOverlay;
	}

	public int getBarWidth() {
		return barWidth;
	}

	public int getBarHeight() {
		return barHeight;
	}

	public int getBaseOffsetY() {
		return baseOffsetY;
	}

	public int getVerticalIncrement() {
		return verticalIncrement;
	}

	public Component getCustomTitle() {
		return customTitle;
	}

	public int getTitleOffsetY() {
		return titleOffsetY;
	}

	public float getFontScale() {
		return fontScale;
	}

	public float getFillRatio() {
		return fillRatio;
	}

	public void renderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
		GuiGraphics guiGraphics = event.getGuiGraphics();
		BossEvent bossEvent = event.getBossEvent();
		int y = event.getY();
		int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
		int barX = screenWidth / 2 - this.barWidth / 2;
		int barY = y + this.baseOffsetY;
		Minecraft.getInstance().getProfiler().push("ICRSweegyPortCustomBossBar");
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		if (this.hasBaseTexture) {
			guiGraphics.blit(this.baseTexture, barX, barY, 0, 0, this.barWidth, this.barHeight, this.barWidth, this.barHeight);
		}

		if (this.hasOverlay) {
			guiGraphics.blit(this.overlayTexture, barX, barY, 0, 0, this.barWidth, this.barHeight, this.barWidth, this.barHeight * 2);
			float activeBarWidth = this.barWidth * this.fillRatio;
			float leftMargin = (this.barWidth - activeBarWidth) / 2.0F;
			int renderWidth = (int) (leftMargin + (activeBarWidth * bossEvent.getProgress()));
			if (renderWidth > 0) {
				guiGraphics.blit(this.overlayTexture, barX, barY, 0, this.barHeight, renderWidth, this.barHeight, this.barWidth, this.barHeight * 2);
			}
		}

		if (this.hasTitle) {
			int originalTextWidth = Minecraft.getInstance().font.width(this.customTitle);
			float scaledTextWidth = originalTextWidth * this.fontScale;
			float textX = (screenWidth / 2.0F) - (scaledTextWidth / 2.0F);
			float textY = barY + this.titleOffsetY;
			guiGraphics.pose().pushPose();
			guiGraphics.pose().translate(textX, textY, 0);
			guiGraphics.pose().scale(this.fontScale, this.fontScale, 1.0F);
			guiGraphics.drawString(Minecraft.getInstance().font, this.customTitle, 0, 0, 16777215);
			guiGraphics.pose().popPose();
		}
		Minecraft.getInstance().getProfiler().pop();
		event.setIncrement(this.verticalIncrement);
	}
}
