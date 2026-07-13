package com.alexguha.schematician.item;

import com.alexguha.schematician.Schematician;
import com.alexguha.schematician.compat.CuriosCompat;
import com.alexguha.schematician.component.SchematicianDataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

// Single source of truth for "which goggles stack is this player wearing". Helmet slot wins;
// with Curios installed the lookup falls through to the Curios "head" slot. Works on both sides:
// Curios syncs its inventory to tracking clients, and vanilla equipment sync covers the helmet.
public final class EquippedGoggles {
    private EquippedGoggles() {}

    private static final boolean CURIOS_LOADED = ModList.get().isLoaded("curios");

    // Returns the equipped goggles stack, or ItemStack.EMPTY when none are worn.
    public static ItemStack find(final Player player) {
        final ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(Schematician.SCHEMATICIANS_GOGGLES.asItem())) {
            return head;
        }
        if (CURIOS_LOADED) {
            return CuriosCompat.findGoggles(player);
        }
        return ItemStack.EMPTY;
    }

    // Equipped AND drafting view toggled on — the gate every render/tick feature uses.
    public static boolean isDraftingViewActive(final Player player) {
        final ItemStack goggles = find(player);
        return !goggles.isEmpty()
                && goggles.getOrDefault(SchematicianDataComponents.DRAFTING_VIEW_ENABLED.get(), Boolean.TRUE);
    }
}
