package com.alexguha.schematician.compat;

import com.alexguha.schematician.Schematician;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

// Simulated's single creative tab ("Create: Simulated") is split into sections (Simulated,
// Aeronautics, ...) with banners. A mixin replaces that tab's buildContents with a walk over
// SimulatedRegistrate.TAB_ITEMS grouped by ITEM_TO_SECTION, and pads rows to fit the banners, so
// NeoForge's BuildCreativeModeTabContentsEvent can't place an item there (and would misalign the
// padding). We join the registrate's own lists instead, right after Aviator's Goggles.
public final class SimulatedCompat {
    private static final ResourceLocation AVIATORS_GOGGLES = ResourceLocation.fromNamespaceAndPath("aeronautics", "aviators_goggles");
    private static final ResourceLocation AERONAUTICS_SECTION = ResourceLocation.fromNamespaceAndPath("aeronautics", "aeronautics");

    private SimulatedCompat() {}

    // Registries are frozen by common setup, so the suppliers in TAB_ITEMS can be resolved here.
    public static void addGogglesToAeronauticsSection() {
        ResourceLocation id = Schematician.SCHEMATICIANS_GOGGLES.getId();
        Supplier<Item> entry = Schematician.SCHEMATICIANS_GOGGLES::get;

        List<Supplier<Item>> tabItems = SimulatedRegistrate.TAB_ITEMS;
        ResourceLocation section = AERONAUTICS_SECTION;
        synchronized (tabItems) {
            int insertAt = tabItems.size();
            for (int i = 0; i < tabItems.size(); i++) {
                if (AVIATORS_GOGGLES.equals(BuiltInRegistries.ITEM.getKey(tabItems.get(i).get()))) {
                    insertAt = i + 1;
                    // The map, not sectionOf(): calling a method on SimulatedRegistrate makes javac
                    // resolve its Registrate superclasses, which aren't on our compile classpath.
                    ResourceLocation aviatorsSection = SimulatedRegistrate.ITEM_TO_SECTION.get(AVIATORS_GOGGLES);
                    if (aviatorsSection != null) section = aviatorsSection;
                    break;
                }
            }
            tabItems.add(insertAt, entry);
        }
        SimulatedRegistrate.ITEM_TO_SECTION.put(id, section);
    }
}
