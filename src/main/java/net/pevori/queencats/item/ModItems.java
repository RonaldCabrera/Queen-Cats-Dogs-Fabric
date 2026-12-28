package net.pevori.queencats.item;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.ModEntities;

public class ModItems {
    public static final Item GOLDEN_FISH = registerItem("golden_fish", GlintedItem::new,
            new Item.Properties().food(ModFoodComponents.GOLDEN_FISH, ModFoodComponents.GOLDEN_FISH_CONSUMABLE));

    public static final Item GOLDEN_BONE = registerItem("golden_bone", GlintedItem::new, new Item.Properties());
    public static final Item GOLDEN_WHEAT = registerItem("golden_wheat", GlintedItem::new, new Item.Properties());
    public static final Item KEMOMIMI_POTION = registerItem("kemomimi_potion", KemomimiPotion::new,
            new Item.Properties().rarity(Rarity.EPIC));

    public static final Item QUEEN_CAT_SPAWN_EGG = spawnEgg("queen_cat", ModEntities.QUEEN_CAT);
    public static final Item PRINCESS_CAT_SPAWN_EGG = spawnEgg("princess_cat", ModEntities.PRINCESS_CAT);
    public static final Item QUEEN_DOG_SPAWN_EGG = spawnEgg("queen_dog", ModEntities.QUEEN_DOG);
    public static final Item PRINCESS_DOG_SPAWN_EGG = spawnEgg("princess_dog", ModEntities.PRINCESS_DOG);
    public static final Item QUEEN_BUNNY_SPAWN_EGG = spawnEgg("queen_bunny", ModEntities.QUEEN_BUNNY);
    public static final Item PRINCESS_BUNNY_SPAWN_EGG = spawnEgg("princess_bunny", ModEntities.PRINCESS_BUNNY);
    public static final Item QUEEN_COW_SPAWN_EGG = spawnEgg("queen_cow", ModEntities.QUEEN_COW);
    public static final Item PRINCESS_COW_SPAWN_EGG = spawnEgg("princess_cow", ModEntities.PRINCESS_COW);
    public static final Item QUEEN_SHEEP_SPAWN_EGG = spawnEgg("queen_sheep", ModEntities.QUEEN_SHEEP);
    public static final Item PRINCESS_SHEEP_SPAWN_EGG = spawnEgg("princess_sheep", ModEntities.PRINCESS_SHEEP);

    private static Item spawnEgg(String entityName, EntityType<?> type) {
        return registerItem(entityName + "_spawn_egg", SpawnEggItem::new,
                new Item.Properties().spawnEgg(type));
    }

    private static Item registerItem(String name, Function<Item.Properties, Item> factory,
                                     Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, name));

        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void registerModItems() {
        QueenCats.LOGGER.info("Registering Mod Items for " + QueenCats.MOD_ID);
    }
}