package com.example.villagerbarter;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Квесты (3 предмета по 64 шт.) и награды для каждой профессии. */
public final class ProfessionData {
	private ProfessionData() {}

	public static final int QUEST_AMOUNT = 64;
	public static final int MIN_BARTER = 10;
	public static final int MAX_BARTER = 64;

	public record Reward(Item item, int min, int max, boolean book) {
		static Reward of(Item i, int min, int max) { return new Reward(i, min, max, false); }
		static Reward one(Item i) { return new Reward(i, 1, 1, false); }
		static Reward book() { return new Reward(Items.ENCHANTED_BOOK, 1, 1, true); }
	}

	private static final Map<String, Item[]> QUESTS = new HashMap<>();
	private static final Map<String, List<Reward>> REWARDS = new HashMap<>();
	private static final Map<String, String> NAMES = new HashMap<>();
	private static final List<Reward> COMMON;

	private static void put(String key, String ru, Item[] quests, List<Reward> rewards) {
		NAMES.put(key, ru);
		QUESTS.put(key, quests);
		REWARDS.put(key, rewards);
	}

	static {
		// Награды "для всех жителей"
		COMMON = List.of(
				Reward.of(Items.BREAD, 4, 10), Reward.of(Items.CARROT, 6, 12), Reward.of(Items.POTATO, 6, 12),
				Reward.of(Items.APPLE, 3, 6), Reward.of(Items.EMERALD, 1, 3), Reward.of(Items.IRON_INGOT, 2, 5),
				Reward.of(Items.COAL, 4, 10), Reward.of(Items.TORCH, 8, 16), Reward.of(Items.OAK_LOG, 8, 16));

		put("none", "Безработный", new Item[]{Items.BREAD, Items.APPLE, Items.CARROT}, COMMON);
		put("nitwit", "Бездельник", new Item[]{Items.BREAD, Items.APPLE, Items.CARROT}, COMMON);

		put("armorer", "Бронник", new Item[]{Items.IRON_INGOT, Items.COAL, Items.GOLD_INGOT}, List.of(
				Reward.one(Items.IRON_HELMET), Reward.one(Items.IRON_CHESTPLATE), Reward.one(Items.IRON_LEGGINGS),
				Reward.one(Items.IRON_BOOTS), Reward.one(Items.CHAINMAIL_HELMET), Reward.one(Items.CHAINMAIL_CHESTPLATE),
				Reward.one(Items.CHAINMAIL_LEGGINGS), Reward.one(Items.CHAINMAIL_BOOTS), Reward.one(Items.SHIELD),
				Reward.one(Items.DIAMOND_BOOTS), Reward.one(Items.DIAMOND_HELMET)));

		put("butcher", "Мясник", new Item[]{Items.BEEF, Items.PORKCHOP, Items.CHICKEN}, List.of(
				Reward.of(Items.COOKED_BEEF, 4, 10), Reward.of(Items.COOKED_PORKCHOP, 4, 10),
				Reward.of(Items.COOKED_CHICKEN, 4, 10), Reward.of(Items.COOKED_MUTTON, 4, 10),
				Reward.of(Items.COOKED_RABBIT, 4, 8), Reward.of(Items.RABBIT_STEW, 1, 3)));

		put("cartographer", "Картограф", new Item[]{Items.PAPER, Items.GLASS_PANE, Items.INK_SAC}, List.of(
				Reward.of(Items.MAP, 1, 3), Reward.one(Items.COMPASS), Reward.of(Items.PAPER, 8, 16),
				Reward.of(Items.ITEM_FRAME, 2, 4), Reward.of(Items.GLASS_PANE, 8, 16), Reward.one(Items.SPYGLASS),
				Reward.of(Items.WHITE_BANNER, 1, 1)));

		put("cleric", "Клерик", new Item[]{Items.REDSTONE, Items.LAPIS_LAZULI, Items.GLOWSTONE_DUST}, List.of(
				Reward.of(Items.ENDER_PEARL, 1, 3), Reward.of(Items.REDSTONE, 8, 16), Reward.of(Items.GLOWSTONE, 2, 6),
				Reward.of(Items.LAPIS_LAZULI, 6, 14), Reward.of(Items.EXPERIENCE_BOTTLE, 2, 6),
				Reward.of(Items.GOLDEN_APPLE, 1, 1), Reward.of(Items.BLAZE_POWDER, 2, 5), Reward.of(Items.GLASS_BOTTLE, 4, 8)));

		put("farmer", "Фермер", new Item[]{Items.WHEAT, Items.CARROT, Items.POTATO}, List.of(
				Reward.of(Items.BREAD, 6, 14), Reward.of(Items.PUMPKIN_PIE, 3, 8), Reward.one(Items.CAKE),
				Reward.of(Items.GOLDEN_CARROT, 2, 6), Reward.of(Items.HAY_BLOCK, 1, 3), Reward.of(Items.BAKED_POTATO, 6, 12),
				Reward.of(Items.COOKIE, 8, 16), Reward.of(Items.MELON_SLICE, 8, 16)));

		put("fisherman", "Рыбак", new Item[]{Items.COD, Items.SALMON, Items.STRING}, List.of(
				Reward.of(Items.COOKED_COD, 4, 10), Reward.of(Items.COOKED_SALMON, 4, 10), Reward.one(Items.FISHING_ROD),
				Reward.of(Items.PUFFERFISH, 1, 3), Reward.one(Items.NAME_TAG), Reward.one(Items.NAUTILUS_SHELL),
				Reward.of(Items.BUCKET, 1, 1), Reward.of(Items.TROPICAL_FISH, 1, 3)));

		put("fletcher", "Лучник", new Item[]{Items.STICK, Items.FEATHER, Items.FLINT}, List.of(
				Reward.of(Items.ARROW, 16, 32), Reward.of(Items.SPECTRAL_ARROW, 8, 16), Reward.one(Items.BOW),
				Reward.one(Items.CROSSBOW), Reward.of(Items.FEATHER, 8, 16), Reward.of(Items.FLINT, 8, 16),
				Reward.of(Items.TRIPWIRE_HOOK, 1, 2)));

		put("leatherworker", "Кожевник", new Item[]{Items.LEATHER, Items.RABBIT_HIDE, Items.STRING}, List.of(
				Reward.of(Items.LEATHER, 4, 10), Reward.one(Items.LEATHER_HELMET), Reward.one(Items.LEATHER_CHESTPLATE),
				Reward.one(Items.LEATHER_LEGGINGS), Reward.one(Items.LEATHER_BOOTS), Reward.one(Items.SADDLE),
				Reward.one(Items.LEATHER_HORSE_ARMOR), Reward.of(Items.RABBIT_HIDE, 4, 8)));

		put("librarian", "Библиотекарь", new Item[]{Items.PAPER, Items.BOOK, Items.LAPIS_LAZULI}, List.of(
				Reward.book(), Reward.book(), Reward.book(), Reward.of(Items.BOOKSHELF, 1, 3),
				Reward.one(Items.NAME_TAG), Reward.of(Items.BOOK, 3, 6), Reward.one(Items.LECTERN),
				Reward.of(Items.EXPERIENCE_BOTTLE, 2, 5)));

		put("mason", "Каменщик", new Item[]{Items.STONE, Items.BRICK, Items.QUARTZ}, List.of(
				Reward.of(Items.BRICKS, 8, 24), Reward.of(Items.QUARTZ_BLOCK, 4, 12), Reward.of(Items.TERRACOTTA, 8, 16),
				Reward.of(Items.POLISHED_ANDESITE, 8, 16), Reward.of(Items.POLISHED_DIORITE, 8, 16),
				Reward.of(Items.POLISHED_GRANITE, 8, 16), Reward.of(Items.STONE_BRICKS, 16, 32),
				Reward.of(Items.CHISELED_STONE_BRICKS, 4, 8)));

		put("shepherd", "Пастух", new Item[]{Items.WHITE_WOOL, Items.RED_DYE, Items.BLUE_DYE}, List.of(
				Reward.of(Items.WHITE_WOOL, 8, 16), Reward.of(Items.RED_WOOL, 4, 8), Reward.of(Items.BLUE_WOOL, 4, 8),
				Reward.of(Items.GREEN_WOOL, 4, 8), Reward.one(Items.SHEARS), Reward.one(Items.PAINTING),
				Reward.of(Items.WHITE_CARPET, 8, 16), Reward.one(Items.WHITE_BED), Reward.one(Items.RED_BANNER)));

		put("toolsmith", "Инструментальщик", new Item[]{Items.STICK, Items.IRON_INGOT, Items.FLINT}, List.of(
				Reward.one(Items.IRON_PICKAXE), Reward.one(Items.IRON_AXE), Reward.one(Items.IRON_SHOVEL),
				Reward.one(Items.IRON_HOE), Reward.one(Items.DIAMOND_PICKAXE), Reward.one(Items.DIAMOND_AXE),
				Reward.one(Items.DIAMOND_SHOVEL), Reward.one(Items.SHEARS), Reward.one(Items.BELL)));

		put("weaponsmith", "Оружейник", new Item[]{Items.IRON_INGOT, Items.BONE, Items.GUNPOWDER}, List.of(
				Reward.one(Items.IRON_SWORD), Reward.one(Items.IRON_AXE), Reward.one(Items.DIAMOND_SWORD),
				Reward.one(Items.DIAMOND_AXE), Reward.one(Items.BOW), Reward.one(Items.SHIELD),
				Reward.one(Items.CROSSBOW), Reward.of(Items.ARROW, 8, 16)));
	}

	public static Item[] quests(String key) { return QUESTS.getOrDefault(key, QUESTS.get("none")); }
	public static List<Reward> rewards(String key) { return REWARDS.getOrDefault(key, COMMON); }
	public static List<Reward> common() { return COMMON; }
	public static String name(String key) { return NAMES.getOrDefault(key, "Житель"); }
}
