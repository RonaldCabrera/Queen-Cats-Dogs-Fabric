package net.pevori.queencats.item;

import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.pevori.queencats.entity.ModEntities;
import net.pevori.queencats.entity.custom.*;
import net.pevori.queencats.entity.variant.*;

public class KemomimiPotion extends GlintedItem{
    public KemomimiPotion(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if(!player.level().isClientSide()) {
            if(!entity.isAlive()) {
                return InteractionResult.PASS;
            }

            switch (entity) {
                case Cat catEntity -> {
                    HumanoidCatEntity humanoidCatEntity = catEntity.isBaby()
                            ? ModEntities.PRINCESS_CAT.create(catEntity.level(), EntitySpawnReason.CONVERSION)
                            : ModEntities.QUEEN_CAT.create(catEntity.level(), EntitySpawnReason.CONVERSION);

                    var animalVariant = Util.getRandom(HumanoidCatVariant.values(), player.getRandom());
                    spawnHumanoidAnimal(humanoidCatEntity, catEntity, player, animalVariant);
                }
                case Wolf wolfEntity -> {
                    HumanoidDogEntity humanoidDogEntity = wolfEntity.isBaby()
                            ? ModEntities.PRINCESS_DOG.create(wolfEntity.level(), EntitySpawnReason.CONVERSION)
                            : ModEntities.QUEEN_DOG.create(wolfEntity.level(), EntitySpawnReason.CONVERSION);

                    var animalVariant = Util.getRandom(HumanoidDogVariant.values(), player.getRandom());
                    spawnHumanoidAnimal(humanoidDogEntity, wolfEntity, player, animalVariant);
                }
                case Rabbit rabbitEntity -> {
                    HumanoidBunnyEntity humanoidBunnyEntity = rabbitEntity.isBaby()
                            ? ModEntities.PRINCESS_BUNNY.create(rabbitEntity.level(), EntitySpawnReason.CONVERSION)
                            : ModEntities.QUEEN_BUNNY.create(rabbitEntity.level(), EntitySpawnReason.CONVERSION);

                    var animalVariant = Util.getRandom(HumanoidBunnyVariant.values(), player.getRandom());
                    spawnHumanoidAnimal(humanoidBunnyEntity, rabbitEntity, player, animalVariant);
                }
                case Cow cowEntity -> {
                    HumanoidCowEntity humanoidCowEntity = cowEntity.isBaby()
                            ? ModEntities.PRINCESS_COW.create(cowEntity.level(), EntitySpawnReason.CONVERSION)
                            : ModEntities.QUEEN_COW.create(cowEntity.level(), EntitySpawnReason.CONVERSION);

                    var animalVariant = Util.getRandom(HumanoidCowVariant.values(), player.getRandom());
                    spawnHumanoidAnimal(humanoidCowEntity, cowEntity, player, animalVariant);
                }
                case Sheep sheepEntity -> {
                    HumanoidSheepEntity humanoidSheepEntity = sheepEntity.isBaby()
                            ? ModEntities.PRINCESS_SHEEP.create(sheepEntity.level(), EntitySpawnReason.CONVERSION)
                            : ModEntities.QUEEN_SHEEP.create(sheepEntity.level(), EntitySpawnReason.CONVERSION);

                    humanoidSheepEntity.setColor(sheepEntity.getColor());
                    spawnHumanoidAnimal(humanoidSheepEntity, sheepEntity, player);
                }
                default -> {
                }
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    public void spawnHumanoidAnimal(HumanoidAnimalEntity humanoid, Animal animal, Player player) {
        humanoid.teleportTo(animal.getX(), animal.getY(), animal.getZ());
        humanoid.setNoAi(animal.isNoAi());

        if (animal.hasCustomName()) {
            humanoid.setCustomName(animal.getCustomName());
            humanoid.setCustomNameVisible(animal.isCustomNameVisible());
        }

        humanoid.setPersistenceRequired();
        humanoid.setOwner(player);
        humanoid.setTame(true, false);
        humanoid.setOrderedToSit(true);

        animal.level().addFreshEntity(humanoid);
        animal.discard();
    }

    public void spawnHumanoidAnimal(HumanoidAnimalEntity humanoid, Animal animal, Player player, HumanoidAnimalVariant variant) {
        humanoid.setVariant(variant);
        spawnHumanoidAnimal(humanoid, animal, player);
    }
}
