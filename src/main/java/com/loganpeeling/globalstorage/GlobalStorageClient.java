package com.loganpeeling.globalstorage;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GlobalStorageClient implements ClientModInitializer {
    static final ItemStack[] STORAGE = new ItemStack[27];
    static Path savePath;
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        for (int i = 0; i < STORAGE.length; i++) STORAGE[i] = ItemStack.EMPTY;
        savePath = MinecraftClient.getInstance().runDirectory.toPath().resolve("global-storage.dat");
        loadStorage();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.globalstorage.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.player != null) client.setScreen(new GlobalStorageScreen());
            }
        });
    }

    static void saveStorage() {
        try {
            NbtCompound root = new NbtCompound();
            NbtList items = new NbtList();
            for (int i = 0; i < STORAGE.length; i++) {
                if (!STORAGE[i].isEmpty()) {
                    NbtCompound entry = new NbtCompound();
                    entry.putInt("Slot", i);
                    entry.put("Stack", ItemStack.CODEC.encodeStart(
                            net.minecraft.nbt.NbtOps.INSTANCE, STORAGE[i]).getOrThrow());
                    items.add(entry);
                }
            }
            root.put("Items", items);
            Files.createDirectories(savePath.getParent());
            NbtIo.write(root, savePath);
        } catch (Exception e) {
            System.err.println("[Global Storage] Could not save storage: " + e.getMessage());
        }
    }

    private static void loadStorage() {
        if (!Files.exists(savePath)) return;
        try {
            NbtCompound root = NbtIo.read(savePath);
            if (root == null) return;
            NbtList items = root.getList("Items").orElse(new NbtList());
            for (int n = 0; n < items.size(); n++) {
                NbtCompound entry = items.getCompound(n).orElse(new NbtCompound());
                int slot = entry.getInt("Slot").orElse(-1);
                if (slot >= 0 && slot < STORAGE.length) {
                    STORAGE[slot] = ItemStack.CODEC.parse(
                            net.minecraft.nbt.NbtOps.INSTANCE, entry.get("Stack")).getOrThrow();
                }
            }
        } catch (Exception e) {
            System.err.println("[Global Storage] Could not load storage: " + e.getMessage());
        }
    }
}
