package com.example.villagerbarter.client;

import com.example.villagerbarter.InvUtil;
import com.example.villagerbarter.ProfessionData;
import com.example.villagerbarter.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class BarterScreen extends Screen {
	private static final int W = 230, H = 170;

	private int mode;
	private String prof;
	private final int[] progress = new int[3];
	private final List<Item> currencies = new ArrayList<>();
	private final List<Integer> currencyIds = new ArrayList<>();
	private int currencyIdx = 0;
	private int amount = ProfessionData.MIN_BARTER;
	private ButtonWidget confirm;

	public BarterScreen(Payloads.OpenScreen p) {
		super(Text.literal("Обмен с жителем"));
		apply(p);
	}

	private void apply(Payloads.OpenScreen p) {
		this.mode = p.mode() == 1 ? 1 : 0;
		this.prof = p.profession();
		for (int i = 0; i < 3; i++) progress[i] = p.progress(i);
		currencies.clear();
		currencyIds.clear();
		currencies.add(Items.EMERALD);
		currencyIds.add(0);
		Item[] q = ProfessionData.quests(prof);
		for (int i = 0; i < 3; i++) {
			if (progress[i] >= ProfessionData.QUEST_AMOUNT) {
				currencies.add(q[i]);
				currencyIds.add(i + 1);
			}
		}
		if (currencyIdx >= currencies.size()) currencyIdx = 0;
	}

	public void update(Payloads.OpenScreen p) {
		apply(p);
		clearAndInit();
	}

	private int left() { return (this.width - W) / 2; }
	private int top() { return (this.height - H) / 2; }

	private int have(Item item) {
		if (client == null || client.player == null) return 0;
		return InvUtil.count(client.player.getInventory(), item);
	}

	@Override
	protected void init() {
		int l = left(), t = top();

		ButtonWidget tabBarter = ButtonWidget.builder(Text.literal("Обмен"), b -> { mode = 0; clearAndInit(); })
				.dimensions(l + 8, t + 8, 70, 20).build();
		tabBarter.active = mode != 0;
		addDrawableChild(tabBarter);

		ButtonWidget tabQuests = ButtonWidget.builder(Text.literal("Квесты"), b -> { mode = 1; clearAndInit(); })
				.dimensions(l + 82, t + 8, 70, 20).build();
		tabQuests.active = mode != 1;
		addDrawableChild(tabQuests);

		addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
				.dimensions(l + W - 68, t + 8, 60, 20).build());

		if (mode == 0) {
			addDrawableChild(ButtonWidget.builder(
					Text.literal("Платить: " + currencies.get(currencyIdx).getName().getString()),
					b -> {
						currencyIdx = (currencyIdx + 1) % currencies.size();
						clearAndInit();
					}).dimensions(l + 8, t + 50, 190, 20).build());

			addDrawableChild(ButtonWidget.builder(Text.literal("-10"), b -> changeAmount(-10)).dimensions(l + 8, t + 80, 30, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.literal("-1"), b -> changeAmount(-1)).dimensions(l + 40, t + 80, 30, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.literal("+1"), b -> changeAmount(1)).dimensions(l + 160, t + 80, 30, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.literal("+10"), b -> changeAmount(10)).dimensions(l + 192, t + 80, 30, 20).build());

			confirm = ButtonWidget.builder(Text.literal("Подтвердить обмен"), b ->
					ClientPlayNetworking.send(new Payloads.Exchange(currencyIds.get(currencyIdx), amount)))
					.dimensions(l + 8, t + 140, W - 16, 20).build();
			addDrawableChild(confirm);
			updateConfirm();
		} else {
			Item[] q = ProfessionData.quests(prof);
			for (int i = 0; i < 3; i++) {
				final int idx = i;
				ButtonWidget deliver = ButtonWidget.builder(Text.literal("Сдать"), b ->
						ClientPlayNetworking.send(new Payloads.DeliverQuest(idx)))
						.dimensions(l + W - 68, t + 52 + i * 32, 60, 20).build();
				deliver.active = progress[i] < ProfessionData.QUEST_AMOUNT && have(q[i]) > 0;
				addDrawableChild(deliver);
			}
		}
	}

	private void changeAmount(int d) {
		amount = Math.max(ProfessionData.MIN_BARTER, Math.min(ProfessionData.MAX_BARTER, amount + d));
		updateConfirm();
	}

	private void updateConfirm() {
		if (confirm != null) confirm.active = have(currencies.get(currencyIdx)) >= amount;
	}

	@Override
	public void tick() {
		if (mode == 0) updateConfirm();
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		int l = left(), t = top();
		ctx.fill(l - 2, t - 2, l + W + 2, t + H + 2, 0xFF6B6B6B);
		ctx.fill(l, t, l + W, t + H, 0xF0181818);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		int l = left(), t = top();
		ctx.drawTextWithShadow(textRenderer, Text.literal("Житель: " + ProfessionData.name(prof)), l + 8, t + 34, 0xFFFFAA);

		if (mode == 0) {
			Item cur = currencies.get(currencyIdx);
			ctx.drawItem(new ItemStack(cur), l + 202, t + 52);
			ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(String.valueOf(amount)), l + 115, t + 86, 0xFFFFFF);
			ctx.drawTextWithShadow(textRenderer, Text.literal("У вас: " + have(cur) + "   (нужно от "
					+ ProfessionData.MIN_BARTER + " до " + ProfessionData.MAX_BARTER + ")"), l + 8, t + 108, 0xAAAAAA);
			ctx.drawTextWithShadow(textRenderer, Text.literal("Награда: предметов от жителя — " + Math.max(1, amount / 10)),
					l + 8, t + 122, 0x88FF88);
		} else {
			Item[] q = ProfessionData.quests(prof);
			for (int i = 0; i < 3; i++) {
				int y = t + 48 + i * 32;
				ctx.drawItem(new ItemStack(q[i]), l + 10, y + 4);
				ctx.drawTextWithShadow(textRenderer, Text.literal("Принеси: " + q[i].getName().getString()), l + 32, y, 0xFFFFFF);
				boolean done = progress[i] >= ProfessionData.QUEST_AMOUNT;
				ctx.drawTextWithShadow(textRenderer,
						Text.literal(done ? "Выполнено ✔" : progress[i] + " / " + ProfessionData.QUEST_AMOUNT),
						l + 32, y + 12, done ? 0x55FF55 : 0xAAAAAA);
			}
			ctx.drawTextWithShadow(textRenderer, Text.literal("Выполненный квест открывает предмет для обмена."),
					l + 8, t + 150, 0x999999);
		}
	}

	@Override
	public boolean shouldPause() { return false; }

	@Override
	public void close() {
		ClientPlayNetworking.send(new Payloads.CloseTrade());
		super.close();
	}
}
