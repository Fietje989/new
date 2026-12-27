package de.fakeitem;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

public class FakeItemClient implements ClientModInitializer {

    public static final String FAKE_TAG = "FakeItemGhost";

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                ClientCommandManager.literal("fakeitem")
                    .then(ClientCommandManager.argument("item", StringArgumentType.greedyString())
                        .executes(ctx -> executeFakeItem(ctx.getSource().getClient(), StringArgumentType.getString(ctx, "item"), 1))
                    )
                    .executes(ctx -> {
                        sendMessage(ctx.getSource().getClient(), "§cNutzung: /fakeitem <item> [anzahl] oder /fakeitem clear");
                        return 0;
                    })
            );

            dispatcher.register(
                ClientCommandManager.literal("fakeitem_count")
                    .then(ClientCommandManager.argument("item", StringArgumentType.word())
                        .then(ClientCommandManager.argument("count", IntegerArgumentType.integer(1, 64))
                            .executes(ctx -> executeFakeItem(
                                ctx.getSource().getClient(),
                                StringArgumentType.getString(ctx, "item"),
                                IntegerArgumentType.getInteger(ctx, "count")
                            ))
                        )
                    )
            );
        });
    }

    private int executeFakeItem(MinecraftClient client, String rawInput, int count) {
        if (client == null || client.player == null) {
            return 0;
        }

        String trimmed = rawInput.trim();
        if (trimmed.equalsIgnoreCase("clear")) {
            clearAllFakeItems(client);
            sendMessage(client, "§aAlle Fake Items wurden entfernt.");
            return 1;
        }

        String[] parts = trimmed.split("\\s+");
        String itemName = parts[0];
        int amount = count;
        if (parts.length > 1) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(parts[1])));
            } catch (NumberFormatException ignored) {
            }
        }

        Item item = resolveItem(itemName);
        if (item == null || item == Items.AIR) {
            sendMessage(client, "§cUnbekanntes Item: §f" + itemName);
            return 0;
        }

        Inventory inventory = client.player.getInventory();
        int freeSlot = findFirstEmptySlot(inventory);
        if (freeSlot == -1) {
            sendMessage(client, "§cKein freier Slot im Inventar gefunden!");
            return 0;
        }

        ItemStack fakeStack = createFakeStack(item, amount);
        inventory.setItem(freeSlot, fakeStack);

        sendMessage(client, "§dFake Item §f" + BuiltInRegistries.ITEM.getKey(item) + " §din Slot §f" + freeSlot + " §dgesetzt.");
        return 1;
    }

    private Item resolveItem(String input) {
        String normalized = input.toLowerCase();
        if (!normalized.contains(":")) {
            normalized = "minecraft:" + normalized;
        }
        Identifier id = Identifier.tryParse(normalized);
        if (id == null) {
            return null;
        }
        Optional<Item> optional = BuiltInRegistries.ITEM.getOptional(id);
        return optional.orElse(null);
    }

    private int findFirstEmptySlot(Inventory inventory) {
        for (int i = 0; i < 36; i++) {
            ItemStack current = inventory.getItem(i);
            if (current == null || current.isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public static ItemStack createFakeStack(Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(FAKE_TAG, true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("§dFake " + item.getName().getString()));
        return stack;
    }

    public static boolean isFakeItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return false;
        }
        try {
            return data.copyTag().getBoolean(FAKE_TAG).orElse(false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearAllFakeItems(MinecraftClient client) {
        if (client == null || client.player == null) {
            return;
        }
        Inventory inv = client.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isFakeItem(inv.getItem(i))) {
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private void sendMessage(MinecraftClient client, String text) {
        if (client != null && client.player != null) {
            client.player.displayClientMessage(Component.literal(text), false);
        }
    }
}
