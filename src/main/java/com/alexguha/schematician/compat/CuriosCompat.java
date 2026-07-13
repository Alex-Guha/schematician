package com.alexguha.schematician.compat;

import com.alexguha.schematician.Schematician;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

// All Curios-touching glue lives here. Curios is optional (compileOnly dep), so this class must
// only be classloaded behind a ModList.isLoaded("curios") gate — EquippedGoggles owns that gate.
// Equipping itself is pure data (data/curios/tags/item/head.json assigns the goggles to the
// "head" slot; data/schematician/curios/entities/players.json gives players that slot).
public final class CuriosCompat {
    private CuriosCompat() {}

    // Searches every Curios slot rather than just "head" — mirrors Create's own goggles compat,
    // which tolerates packs re-tagging items into custom slots.
    public static ItemStack findGoggles(final Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(Schematician.SCHEMATICIANS_GOGGLES.asItem()))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }
}
