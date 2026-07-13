package com.alexguha.schematician;

import com.alexguha.schematician.config.SchematicianClientConfig;
import com.alexguha.schematician.item.EquippedGoggles;
import com.alexguha.schematician.net.ToggleDraftingViewPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

// Both keys default to unbound — in a Create-heavy pack most letters are already taken, so we
// let the user pick. The drafting-view toggle only fires a packet while goggles are actually
// equipped (helmet or Curios slot); the server re-checks anyway, this just skips useless traffic.
@EventBusSubscriber(modid = Schematician.MODID, value = Dist.CLIENT)
public final class SchematicianKeyMappings {
    private SchematicianKeyMappings() {}

    private static final String CATEGORY = "key.categories." + Schematician.MODID;

    public static final KeyMapping TOGGLE_DRAFTING_VIEW = new KeyMapping(
            "key." + Schematician.MODID + ".toggle_drafting_view",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    public static final KeyMapping TOGGLE_FORCE_TOOLTIP = new KeyMapping(
            "key." + Schematician.MODID + ".toggle_force_tooltip",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY);

    // Mod-bus event — registered manually from the SchematicianClient constructor, same reason
    // as its other mod-bus listeners (@EventBusSubscriber.Bus is deprecated in 21.1).
    static void onRegisterKeyMappings(final RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_DRAFTING_VIEW);
        event.register(TOGGLE_FORCE_TOOLTIP);
    }

    @SubscribeEvent
    static void onClientTick(final ClientTickEvent.Post event) {
        final LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        while (TOGGLE_DRAFTING_VIEW.consumeClick()) {
            if (!EquippedGoggles.find(player).isEmpty()) {
                PacketDistributor.sendToServer(ToggleDraftingViewPacket.INSTANCE);
            }
        }

        // Client-only config flip — same effect as /schematician tooltip toggle, echoed to the
        // action bar instead of chat.
        while (TOGGLE_FORCE_TOOLTIP.consumeClick()) {
            final boolean next = !SchematicianClientConfig.FORCE_TOOLTIP_ENABLED.get();
            SchematicianClientConfig.FORCE_TOOLTIP_ENABLED.set(next);
            player.displayClientMessage(Component.translatable(
                    "commands." + Schematician.MODID + ".tooltip." + (next ? "enabled" : "disabled")), true);
        }
    }
}
