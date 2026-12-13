package com.example.villagerbarter;

import com.example.villagerbarter.net.Payloads;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.passive.VillagerEntity;

public class VillagerBarter implements ModInitializer {
	public static final String MOD_ID = "villagerbarter";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(Payloads.RequestScreen.ID, Payloads.RequestScreen.CODEC);
		PayloadTypeRegistry.playC2S().register(Payloads.DeliverQuest.ID, Payloads.DeliverQuest.CODEC);
		PayloadTypeRegistry.playC2S().register(Payloads.Exchange.ID, Payloads.Exchange.CODEC);
		PayloadTypeRegistry.playC2S().register(Payloads.CloseTrade.ID, Payloads.CloseTrade.CODEC);
		PayloadTypeRegistry.playS2C().register(Payloads.OpenScreen.ID, Payloads.OpenScreen.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestScreen.ID, (payload, ctx) -> {
			VillagerEntity v = TradeLogic.findVillager(ctx.player());
			if (v != null) TradeLogic.sendOpen(ctx.player(), v, payload.mode());
		});
		ServerPlayNetworking.registerGlobalReceiver(Payloads.DeliverQuest.ID,
				(payload, ctx) -> TradeLogic.deliver(ctx.player(), payload.index()));
		ServerPlayNetworking.registerGlobalReceiver(Payloads.Exchange.ID,
				(payload, ctx) -> TradeLogic.exchange(ctx.player(), payload.currency(), payload.amount()));
		ServerPlayNetworking.registerGlobalReceiver(Payloads.CloseTrade.ID,
				(payload, ctx) -> ctx.player().closeHandledScreen());
	}
}
