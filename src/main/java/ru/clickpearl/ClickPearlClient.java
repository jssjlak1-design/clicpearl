package ru.clickpearl;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * Click Pearl: on the key you choose in Options > Controls, switches to an ender pearl
 * in your hotbar, throws it, and switches back to the slot you were holding.
 * The key is unbound by default - pick it yourself in Controls.
 */
public class ClickPearlClient implements ClientModInitializer {
    public static final String MOD_ID = "clickpearl";

    private static KeyMapping throwKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        throwKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.clickpearl.throw",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (throwKey.consumeClick()) {
                throwPearl(client);
            }
        });
    }

    private static void throwPearl(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            return;
        }

        Inventory inv = player.getInventory();
        int previous = inv.getSelectedSlot();

        int slot = -1;
        if (inv.getItem(previous).is(Items.ENDER_PEARL)) {
            slot = previous;
        } else {
            for (int i = 0; i < 9; i++) {
                if (inv.getItem(i).is(Items.ENDER_PEARL)) {
                    slot = i;
                    break;
                }
            }
        }

        if (slot == -1) {
            player.displayClientMessage(Component.translatable("message.clickpearl.no_pearl"), true);
            return;
        }

        if (slot != previous) {
            inv.setSelectedSlot(slot);
        }
        client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        player.swing(InteractionHand.MAIN_HAND);
        if (slot != previous) {
            inv.setSelectedSlot(previous);
        }
    }
}
