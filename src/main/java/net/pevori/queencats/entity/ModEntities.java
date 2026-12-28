package net.pevori.queencats.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.entity.custom.*;

public class ModEntities {
    public static final float queenSizeHeight = 1.9f;
    public static final float queenSizeWidth = 0.5f;
    public static final float princessSizeHeight = 1.5f;
    public static final float princessSizeWidth = 0.45f;

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(
                Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, name));

        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    private static <T extends Entity> EntityType<T> queen(String name, EntityType.EntityFactory<T> factory) {
        return register(name, EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(queenSizeWidth, queenSizeHeight));
    }

    private static <T extends Entity> EntityType<T> princess(String name, EntityType.EntityFactory<T> factory) {
        return register(name, EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(princessSizeWidth, princessSizeHeight));
    }

    public static final EntityType<QueenCatEntity> QUEEN_CAT = queen("queen_cat", QueenCatEntity::new);
    public static final EntityType<PrincessCatEntity> PRINCESS_CAT = princess("princess_cat", PrincessCatEntity::new);
    public static final EntityType<QueenDogEntity> QUEEN_DOG = queen("queen_dog", QueenDogEntity::new);
    public static final EntityType<PrincessDogEntity> PRINCESS_DOG = princess("princess_dog", PrincessDogEntity::new);
    public static final EntityType<QueenBunnyEntity> QUEEN_BUNNY = queen("queen_bunny", QueenBunnyEntity::new);
    public static final EntityType<PrincessBunnyEntity> PRINCESS_BUNNY = princess("princess_bunny", PrincessBunnyEntity::new);
    public static final EntityType<QueenCowEntity> QUEEN_COW = queen("queen_cow", QueenCowEntity::new);
    public static final EntityType<PrincessCowEntity> PRINCESS_COW = princess("princess_cow", PrincessCowEntity::new);
    public static final EntityType<QueenSheepEntity> QUEEN_SHEEP = queen("queen_sheep", QueenSheepEntity::new);
    public static final EntityType<PrincessSheepEntity> PRINCESS_SHEEP = princess("princess_sheep", PrincessSheepEntity::new);

    public static void registerModEntities() {
        QueenCats.LOGGER.info("Registering Mod Entities for " + QueenCats.MOD_ID);
    }
}
