package com.example.villagerbarter;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class InvUtil {
	private InvUtil() {}

	public static int count(PlayerInventory inv, Item item) {
		int c = 0;
		for (int i = 0; i < inv.main.size(); i++) {
			ItemStack s = inv.main.get(i);
			if (s.isOf(item)) c += s.getCount();
		}
		return c;
	}

	public static void remove(PlayerInventory inv, Item item, int amount) {
		for (int i = 0; i < inv.main.size() && amount > 0; i++) {
			ItemStack s = inv.main.get(i);
			if (s.isOf(item)) {
				int t = Math.min(amount, s.getCount());
				s.decrement(t);
				amount -= t;
			}
		}
	}
}
