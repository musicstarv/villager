package com.example.villagerbarter.mixin;

import com.example.villagerbarter.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends HandledScreen<MerchantScreenHandler> {
	public MerchantScreenMixin(MerchantScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void villagerbarter$addButtons(CallbackInfo ci) {
		int bx = this.x + 276 + 4;
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Обмен"),
				b -> ClientPlayNetworking.send(new Payloads.RequestScreen(0)))
				.dimensions(bx, this.y + 4, 70, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Квесты"),
				b -> ClientPlayNetworking.send(new Payloads.RequestScreen(1)))
				.dimensions(bx, this.y + 28, 70, 20).build());
	}
}
