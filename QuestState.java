package com.example.villagerbarter;

import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

/** Прогресс квестов: игрок + профессия -> сдано предметов по 3 квестам. */
public class QuestState extends PersistentState {
	public static final PersistentState.Type<QuestState> TYPE =
			new PersistentState.Type<>(QuestState::new, QuestState::fromNbt, DataFixTypes.LEVEL);

	private final Map<String, int[]> data = new HashMap<>();

	public static QuestState get(MinecraftServer server) {
		return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, VillagerBarter.MOD_ID + "_quests");
	}

	private static String key(ServerPlayerEntity player, String prof) {
		return player.getUuidAsString() + ":" + prof;
	}

	public int[] progress(ServerPlayerEntity player, String prof) {
		int[] p = data.get(key(player, prof));
		return p == null ? new int[3] : p.clone();
	}

	public void set(ServerPlayerEntity player, String prof, int[] progress) {
		data.put(key(player, prof), progress.clone());
		markDirty();
	}

	public static QuestState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		QuestState s = new QuestState();
		for (String k : nbt.getKeys()) {
			int[] arr = nbt.getIntArray(k);
			if (arr.length == 3) s.data.put(k, arr);
		}
		return s;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		data.forEach(nbt::putIntArray);
		return nbt;
	}
}
