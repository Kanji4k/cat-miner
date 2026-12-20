package com.lanvexplayz.catminer;

import net.fabricmc.api.ClientModInitializer;

public class CatMinerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CatConfig.load();
	}
}
