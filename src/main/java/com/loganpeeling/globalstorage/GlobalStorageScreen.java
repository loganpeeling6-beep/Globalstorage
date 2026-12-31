package com.loganpeeling.globalstorage;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class GlobalStorageScreen extends Screen {
    private static final int SLOT = 18;
    private static final int COLS = 9;
    private static final int ROWS = 3;
    private int left;
    private int top;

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
        int panelTop = top - 28;
        context.fill(panelLeft, panelTop, left + COLS * SLOT + 8, top + ROWS * SLOT + 8, 0xC0101010);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, panelTop + 8, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer,
                Text.literal("Click a slot to move items to/from your selected hotbar slot."),
                panelLeft + 8, top + ROWS * SLOT + 12, 0xCCCCCC);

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
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int col = ((int) mouseX - left) / SLOT;
        int row = ((int) mouseY - top) / SLOT;
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return super.mouseClicked(click, doubled);
        int x = left + col * SLOT;
        int y = top + row * SLOT;
        if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16) return true;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return true;
        ItemStack held = client.player.getInventory().getSelectedStack();
        ItemStack stored = GlobalStorageClient.STORAGE[row * COLS + col];

        if (button == 0) {
            if (stored.isEmpty() && !held.isEmpty()) {
                GlobalStorageClient.STORAGE[row * COLS + col] = held.copy();
                held.setCount(0);
            } else if (!stored.isEmpty() && held.isEmpty()) {
                client.player.getInventory().setStack(client.player.getInventory().getSelectedSlot(), stored.copy());
                GlobalStorageClient.STORAGE[row * COLS + col] = ItemStack.EMPTY;
            } else if (!stored.isEmpty()) {
                GlobalStorageClient.STORAGE[row * COLS + col] = held.copy();
                client.player.getInventory().setStack(client.player.getInventory().getSelectedSlot(), stored.copy());
            }
        } else if (button == 1) {
            if (stored.isEmpty() && !held.isEmpty()) {
                ItemStack one = held.copyWithCount(1);
                GlobalStorageClient.STORAGE[row * COLS + col] = one;
                held.decrement(1);
            } else if (!stored.isEmpty() && held.isEmpty()) {
                ItemStack one = stored.copyWithCount(1);
                client.player.getInventory().setStack(client.player.getInventory().getSelectedSlot(), one);
                stored.decrement(1);
                if (stored.isEmpty()) GlobalStorageClient.STORAGE[row * COLS + col] = ItemStack.EMPTY;
            } else if (!stored.isEmpty() && ItemStack.areItemsAndComponentsEqual(stored, held)
                    && held.getCount() < held.getMaxCount()) {
                held.increment(1);
                stored.decrement(1);
                if (stored.isEmpty()) GlobalStorageClient.STORAGE[row * COLS + col] = ItemStack.EMPTY;
            }
        }
        GlobalStorageClient.saveStorage();
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}