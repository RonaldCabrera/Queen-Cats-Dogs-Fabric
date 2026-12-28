package net.pevori.queencats.item;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.pevori.queencats.QueenCats;

public class ModItemGroup {
    public static CreativeModeTab QUEENCATS = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "queencats"),
            FabricCreativeModeTab.builder().title(Component.literal("Queen Cats & Dogs"))
                    .icon(() -> new ItemStack(ModItems.GOLDEN_FISH)).displayItems((displayContext, entries) -> {
                        entries.accept(ModItems.GOLDEN_FISH);
                        entries.accept(ModItems.GOLDEN_BONE);
                        entries.accept(ModItems.GOLDEN_WHEAT);
                        entries.accept(ModItems.KEMOMIMI_POTION);

                        entries.accept(ModItems.QUEEN_CAT_SPAWN_EGG);
                        entries.accept(ModItems.PRINCESS_CAT_SPAWN_EGG);
                        entries.accept(ModItems.QUEEN_DOG_SPAWN_EGG);
                        entries.accept(ModItems.PRINCESS_DOG_SPAWN_EGG);
                        entries.accept(ModItems.QUEEN_BUNNY_SPAWN_EGG);
                        entries.accept(ModItems.PRINCESS_BUNNY_SPAWN_EGG);
                        entries.accept(ModItems.QUEEN_COW_SPAWN_EGG);
                        entries.accept(ModItems.PRINCESS_COW_SPAWN_EGG);
                        entries.accept(ModItems.QUEEN_SHEEP_SPAWN_EGG);
                        entries.accept(ModItems.PRINCESS_SHEEP_SPAWN_EGG);
                    }).build());

    public static void registerItemGroups() {

    }
}
