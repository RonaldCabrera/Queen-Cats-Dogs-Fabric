package net.pevori.queencats.sound;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.pevori.queencats.QueenCats;

public class ModSounds {
    public static SoundEvent HUMANOID_CAT_AMBIENT = registerSoundEvent("humanoid_cat_ambient");
    public static SoundEvent HUMANOID_CAT_EAT = registerSoundEvent("humanoid_cat_eat");
    public static SoundEvent HUMANOID_CAT_HURT = registerSoundEvent("humanoid_cat_hurt");
    public static SoundEvent HUMANOID_CAT_DEATH = registerSoundEvent("humanoid_cat_death");

    public static SoundEvent HUMANOID_DOG_AMBIENT = registerSoundEvent("humanoid_dog_ambient");
    public static SoundEvent HUMANOID_DOG_EAT = registerSoundEvent("humanoid_dog_eat");
    public static SoundEvent HUMANOID_DOG_HURT = registerSoundEvent("humanoid_dog_hurt");
    public static SoundEvent HUMANOID_DOG_ANGRY = registerSoundEvent("humanoid_dog_angry");
    public static SoundEvent HUMANOID_DOG_DEATH = registerSoundEvent("humanoid_dog_death");

    public static SoundEvent HUMANOID_BUNNY_AMBIENT = registerSoundEvent("humanoid_bunny_ambient");
    public static SoundEvent HUMANOID_BUNNY_EAT = registerSoundEvent("humanoid_bunny_eat");
    public static SoundEvent HUMANOID_BUNNY_HURT = registerSoundEvent("humanoid_bunny_hurt");
    public static SoundEvent HUMANOID_BUNNY_DEATH = registerSoundEvent("humanoid_bunny_death");

    public static SoundEvent HUMANOID_COW_AMBIENT = registerSoundEvent("humanoid_cow_ambient");
    public static SoundEvent HUMANOID_COW_EAT = registerSoundEvent("humanoid_cow_eat");
    public static SoundEvent HUMANOID_COW_HURT = registerSoundEvent("humanoid_cow_hurt");
    public static SoundEvent HUMANOID_COW_DEATH = registerSoundEvent("humanoid_cow_death");
    public static SoundEvent HUMANOID_COW_MILK = registerSoundEvent("humanoid_cow_milk");

    public static SoundEvent HUMANOID_SHEEP_AMBIENT = registerSoundEvent("humanoid_sheep_ambient");
    public static SoundEvent HUMANOID_SHEEP_EAT = registerSoundEvent("humanoid_sheep_eat");
    public static SoundEvent HUMANOID_SHEEP_HURT = registerSoundEvent("humanoid_sheep_hurt");
    public static SoundEvent HUMANOID_SHEEP_DEATH = registerSoundEvent("humanoid_sheep_death");
    public static SoundEvent HUMANOID_SHEEP_SHEAR = registerSoundEvent("humanoid_sheep_shear");

    public static SoundEvent HUMANOID_ENTITY_SILENT = registerSoundEvent("humanoid_entity_silent");

    private static SoundEvent registerSoundEvent(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static SoundEvent soundEventByConfig(boolean config, SoundEvent entitySound) {
        if(!config) {
            return ModSounds.HUMANOID_ENTITY_SILENT;
        }

        return entitySound;
    }

    public static void registerSounds() {
        QueenCats.LOGGER.info("Registering Mod Sounds for " + QueenCats.MOD_ID);
    }
}
