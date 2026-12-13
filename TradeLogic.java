package com.example.villagerbarter;

import com.example.villagerbarter.net.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class TradeLogic {
	private TradeLogic() {}

	/** Житель, с которым игрок сейчас торгует (открыто обычное окно торговли). */
	public static VillagerEntity findVillager(ServerPlayerEntity player) {
		List<VillagerEntity> list = player.getServerWorld().getEntitiesByClass(
				VillagerEntity.class, player.getBoundingBox().expand(10.0), v -> v.getCustomer() == player);
		return list.isEmpty() ? null : list.get(0);
	}

	public static String profKey(VillagerEntity v) {
		return v.getVillagerData().getProfession().getKey()
				.map(k -> k.getValue().getPath()).orElse("none");
	}

	public static void sendOpen(ServerPlayerEntity player, VillagerEntity v, int mode) {
		String key = profKey(v);
		int[] p = QuestState.get(player.getServer()).progress(player, key);
		ServerPlayNetworking.send(player, new Payloads.OpenScreen(mode, key, p[0], p[1], p[2]));
	}

	public static void deliver(ServerPlayerEntity player, int index) {
		VillagerEntity v = findVillager(player);
		if (v == null || index < 0 || index > 2) return;
		String key = profKey(v);
		Item item = ProfessionData.quests(key)[index];
		QuestState state = QuestState.get(player.getServer());
		int[] p = state.progress(player, key);
		int need = ProfessionData.QUEST_AMOUNT - p[index];
		int take = Math.min(need, InvUtil.count(player.getInventory(), item));
		if (take > 0) {
			InvUtil.remove(player.getInventory(), item, take);
			p[index] += take;
			state.set(player, key, p);
			v.playSound(SoundEvents.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
			if (p[index] >= ProfessionData.QUEST_AMOUNT) {
				player.sendMessage(Text.literal("Квест выполнен! Теперь «" + item.getName().getString()
						+ "» можно использовать для обмена."), true);
			}
		} else {
			v.playSound(SoundEvents.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
		}
		sendOpen(player, v, 1);
	}

	public static void exchange(ServerPlayerEntity player, int currency, int amount) {
		VillagerEntity v = findVillager(player);
		if (v == null) return;
		if (amount < ProfessionData.MIN_BARTER || amount > ProfessionData.MAX_BARTER) return;
		String key = profKey(v);

		Item pay;
		if (currency == 0) {
			pay = Items.EMERALD;
		} else if (currency >= 1 && currency <= 3) {
			int[] p = QuestState.get(player.getServer()).progress(player, key);
			if (p[currency - 1] < ProfessionData.QUEST_AMOUNT) return; // квест не выполнен
			pay = ProfessionData.quests(key)[currency - 1];
		} else {
			return;
		}

		if (InvUtil.count(player.getInventory(), pay) < amount) {
			v.playSound(SoundEvents.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
			player.sendMessage(Text.literal("Недостаточно предметов для обмена."), true);
			return;
		}
		InvUtil.remove(player.getInventory(), pay, amount);

		int rolls = Math.max(1, amount / 10);
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		List<ProfessionData.Reward> prof = ProfessionData.rewards(key);
		for (int i = 0; i < rolls; i++) {
			List<ProfessionData.Reward> pool = (rnd.nextInt(100) < 25) ? ProfessionData.common() : prof;
			ProfessionData.Reward r = pool.get(rnd.nextInt(pool.size()));
			ItemStack stack = r.book() ? randomBook(player) : new ItemStack(r.item(), r.min() + rnd.nextInt(r.max() - r.min() + 1));
			throwToPlayer(v, player, stack);
		}
		v.playSound(SoundEvents.ENTITY_VILLAGER_TRADE, 1.0f, 1.0f);
		player.sendMessage(Text.literal("Обмен завершён! Предметов от жителя: " + rolls), true);
	}

	private static ItemStack randomBook(ServerPlayerEntity player) {
		ThreadLocalRandom rnd = ThreadLocalRandom.current();
		List<RegistryEntry.Reference<Enchantment>> all = new ArrayList<>();
		player.getServerWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).streamEntries()
				.filter(e -> !e.isIn(EnchantmentTags.CURSE)).forEach(all::add);
		ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
		if (all.isEmpty()) return book;
		RegistryEntry.Reference<Enchantment> ench = all.get(rnd.nextInt(all.size()));
		int level = 1 + rnd.nextInt(Math.max(1, ench.value().getMaxLevel()));
		ItemEnchantmentsComponent.Builder b = new ItemEnchantmentsComponent.Builder(ItemEnchantmentsComponent.DEFAULT);
		b.add(ench, level);
		book.set(DataComponentTypes.STORED_ENCHANTMENTS, b.build());
		return book;
	}

	private static void throwToPlayer(VillagerEntity v, ServerPlayerEntity player, ItemStack stack) {
		ItemEntity e = new ItemEntity(v.getWorld(), v.getX(), v.getEyeY() - 0.3, v.getZ(), stack);
		Vec3d dir = player.getPos().add(0, 1.0, 0).subtract(v.getPos().add(0, v.getEyeHeight(v.getPose()), 0)).normalize().multiply(0.35);
		e.setVelocity(dir.x, dir.y + 0.1, dir.z);
		e.setToDefaultPickupDelay();
		v.getWorld().spawnEntity(e);
	}
}
