package com.example.villagerbarter.net;

import com.example.villagerbarter.VillagerBarter;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class Payloads {
	private Payloads() {}

	/** Клиент -> сервер: открыть наш экран (0 = обмен, 1 = квесты). */
	public record RequestScreen(int mode) implements CustomPayload {
		public static final Id<RequestScreen> ID = new Id<>(Identifier.of(VillagerBarter.MOD_ID, "request_screen"));
		public static final PacketCodec<ByteBuf, RequestScreen> CODEC =
				PacketCodecs.VAR_INT.xmap(RequestScreen::new, RequestScreen::mode);
		@Override public Id<? extends CustomPayload> getId() { return ID; }
	}

	/** Клиент -> сервер: сдать предметы для квеста с номером index (0..2). */
	public record DeliverQuest(int index) implements CustomPayload {
		public static final Id<DeliverQuest> ID = new Id<>(Identifier.of(VillagerBarter.MOD_ID, "deliver_quest"));
		public static final PacketCodec<ByteBuf, DeliverQuest> CODEC =
				PacketCodecs.VAR_INT.xmap(DeliverQuest::new, DeliverQuest::index);
		@Override public Id<? extends CustomPayload> getId() { return ID; }
	}

	/** Клиент -> сервер: обмен. currency: 0 = изумруды, 1..3 = квестовые предметы. */
	public record Exchange(int currency, int amount) implements CustomPayload {
		public static final Id<Exchange> ID = new Id<>(Identifier.of(VillagerBarter.MOD_ID, "exchange"));
		public static final PacketCodec<ByteBuf, Exchange> CODEC = PacketCodec.tuple(
				PacketCodecs.VAR_INT, Exchange::currency,
				PacketCodecs.VAR_INT, Exchange::amount,
				Exchange::new);
		@Override public Id<? extends CustomPayload> getId() { return ID; }
	}

	/** Клиент -> сервер: закрыть торговлю. */
	public record CloseTrade() implements CustomPayload {
		public static final Id<CloseTrade> ID = new Id<>(Identifier.of(VillagerBarter.MOD_ID, "close_trade"));
		public static final PacketCodec<ByteBuf, CloseTrade> CODEC = PacketCodec.unit(new CloseTrade());
		@Override public Id<? extends CustomPayload> getId() { return ID; }
	}

	/** Сервер -> клиент: открыть/обновить экран. */
	public record OpenScreen(int mode, String profession, int p0, int p1, int p2) implements CustomPayload {
		public static final Id<OpenScreen> ID = new Id<>(Identifier.of(VillagerBarter.MOD_ID, "open_screen"));
		public static final PacketCodec<ByteBuf, OpenScreen> CODEC = PacketCodec.tuple(
				PacketCodecs.VAR_INT, OpenScreen::mode,
				PacketCodecs.STRING, OpenScreen::profession,
				PacketCodecs.VAR_INT, OpenScreen::p0,
				PacketCodecs.VAR_INT, OpenScreen::p1,
				PacketCodecs.VAR_INT, OpenScreen::p2,
				OpenScreen::new);
		@Override public Id<? extends CustomPayload> getId() { return ID; }
		public int progress(int i) { return i == 0 ? p0 : i == 1 ? p1 : p2; }
	}
}
