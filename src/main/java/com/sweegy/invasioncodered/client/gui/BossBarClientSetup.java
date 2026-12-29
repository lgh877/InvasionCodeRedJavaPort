package com.sweegy.invasioncodered.client.gui;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BossBarClientSetup {
    private BossBarClientSetup() {}

	public static final Map<UUID, Integer> bossBarRenderTypes = new ConcurrentHashMap<>();

	public static void removeBossBarRender(UUID bossBar) {
		bossBarRenderTypes.remove(bossBar);
	}

	public static void setBossBarRender(UUID bossBar, int renderType) {
		bossBarRenderTypes.put(bossBar, renderType);
	}

	public static Integer getBossBarRenderType(UUID bossBar) {
		return bossBarRenderTypes.get(bossBar);
	}

	public static boolean hasBossBarRenderType(UUID bossBar) {
		return bossBarRenderTypes.containsKey(bossBar);
	}
}
