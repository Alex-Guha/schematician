package com.alexguha.schematician.net;

import com.alexguha.schematician.Schematician;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

// Client -> Server, sent by the toggle keybind. Carries no data — the server re-resolves the
// equipped goggles itself (helmet slot or Curios), so a stale/malicious client can't target an
// arbitrary stack. No-op if no goggles are equipped.
public record ToggleDraftingViewPacket() implements CustomPacketPayload {

    public static final ToggleDraftingViewPacket INSTANCE = new ToggleDraftingViewPacket();

    public static final Type<ToggleDraftingViewPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Schematician.MODID, "toggle_drafting_view"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleDraftingViewPacket> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
