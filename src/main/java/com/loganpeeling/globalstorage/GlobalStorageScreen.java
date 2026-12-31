package com.loganpeeling.globalstorage;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class GlobalStorageScreen extends Screen {
    private static final int SLOT = 18;
    private static final int COLS = 9;
    private static final int ROWS = 3;
    private int left;
    private int top;
    private boolean multiplayerWarningShown;

    public GlobalStorageScreen() {
        super(Text.literal("Global Storage"));
    }

    @Override
    protected void init() {
        left = (width - COLS * SLOT) / 2;
        top = (height - ROWS * SLOT) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelLeft = left - 8;
        int panelTop = top - 34;
        context.fill(panelLeft, panelTop, left + COLS * SLOT + 8, top + ROWS * SLOT + 28, 0xC0101010);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, panelTop + 8, 0xFFFFFF);

        boolean singleplayer = getIntegratedPlayer() != null;
        Text status = singleplayer
                ? Text.literal("Single-player: transfers use the integrated server inventory.")
                : Text.literal("Multiplayer: view-only. The server must approve inventory transfers.");
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2,
                panelTop + 21, singleplayer ? 0xA0FFA0 : 0xFFCC70);

        for (int i = 0; i < GlobalStorageClient.STORAGE.length; i++) {
            int x = left + (i % COLS) * SLOT;
            int y = top + (i / COLS) * SLOT;
            context.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
            context.fill(x + 1, y + 1, x + 15, y + 15, 0xFF373737);
            ItemStack stack = GlobalStorageClient.STORAGE[i];
            if (!stack.isEmpty()) context.drawItem(stack, x, y);
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                context.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
                if (!stack.isEmpty()) context.drawItemTooltip(textRenderer, stack, mouseX, mouseY);
            }
        }
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Left-click: move/swap stack   Right-click: move one item"),
                width / 2, top + ROWS * SLOT + 12, 0xCCCCCC);
        super.render(context, mouseX, mouseY, delta);
    }

    private ServerPlayerEntity getIntegratedPlayer() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getServer() == null) return null;
        return client.getServer().getPlayerManager().getPlayer(client.player.getUuid());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int col = ((int) mouseX - left) / SLOT;
        int row = ((int) mouseY - top) / SLOT;
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS)
            return super.mouseClicked(click, doubled);

        int x = left + col * SLOT;
        int y = top + row * SLOT;
        if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16)
            return true;

        ServerPlayerEntity serverPlayer = getIntegratedPlayer();
        if (serverPlayer == null) {
            if (!multiplayerWarningShown) {
                MinecraftClient.getInstance().player.sendMessage(
                        Text.literal("Global Storage is view-only on multiplayer servers. Server approval is required to move real items."),
                        true);
                multiplayerWarningShown = true;
            }
            return true;
        }

        int index = row * COLS + col;
        ItemStack held = serverPlayer.getInventory().getSelectedStack();
        ItemStack stored = GlobalStorageClient.STORAGE[index];

        if (button == 0) {
            if (stored.isEmpty() && !held.isEmpty()) {
                GlobalStorageClient.STORAGE[index] = held.copy();
                held.setCount(0);
            } else if (!stored.isEmpty() && held.isEmpty()) {
                serverPlayer.getInventory().setStack(serverPlayer.getInventory().getSelectedSlot(), stored.copy());
                GlobalStorageClient.STORAGE[index] = ItemStack.EMPTY;
            } else if (!stored.isEmpty() && !held.isEmpty()) {
                GlobalStorageClient.STORAGE[index] = held.copy();
                serverPlayer.getInventory().setStack(serverPlayer.getInventory().getSelectedSlot(), stored.copy());
            }
        } else if (button == 1) {
            if (stored.isEmpty() && !held.isEmpty()) {
                GlobalStorageClient.STORAGE[index] = held.copyWithCount(1);
                held.decrement(1);
            } else if (!stored.isEmpty() && held.isEmpty()) {
                serverPlayer.getInventory().setStack(serverPlayer.getInventory().getSelectedSlot(), stored.copyWithCount(1));
                stored.decrement(1);
                if (stored.isEmpty()) GlobalStorageClient.STORAGE[index] = ItemStack.EMPTY;
            } else if (!stored.isEmpty() && ItemStack.areItemsAndComponentsEqual(stored, held)
                    && held.getCount() < held.getMaxCount()) {
                held.increment(1);
                stored.decrement(1);
                if (stored.isEmpty()) GlobalStorageClient.STORAGE[index] = ItemStack.EMPTY;
            }
        }

        serverPlayer.getInventory().markDirty();
        serverPlayer.playerScreenHandler.sendContentUpdates();
        GlobalStorageClient.saveStorage();
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}