package com.example.villagerbarter.client;

import com.example.villagerbarter.net.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

public class VillagerBarterClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenScreen.ID, (payload, ctx) -> {
			MinecraftClient mc = ctx.client();
			if (mc.currentScreen instanceof BarterScreen s) {
				s.update(payload);
			} else {
				mc.setScreen(new BarterScreen(payload));
			}
		});
	}
}
