package net.pevori.queencats.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.pevori.queencats.entity.ModEntities;
import net.pevori.queencats.item.ModItems;
import org.jetbrains.annotations.Nullable;

public class QueenBunnyEntity extends HumanoidBunnyEntity {
    public QueenBunnyEntity(EntityType<? extends HumanoidBunnyEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder setAttributes() {
        return TamableAnimal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ATTACK_SPEED, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0D, 8.0F, 3.0F));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.0D, Ingredient.of(ModItems.GOLDEN_WHEAT), false));
        this.goalSelector.addGoal(5, new MoveBackToVillageGoal(this, 1.0D, false));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        PrincessBunnyEntity child = ModEntities.PRINCESS_BUNNY.create(level, EntitySpawnReason.BREEDING);
        if (child == null) return null;

        child.setBunnyVariant(this.getBunnyVariant());

        if (this.isTame()) {
            child.setOwnerReference(this.getOwnerReference());
            child.setTame(true, false);
        }

        return child;
    }

    @Override
    public void setTame(boolean tame, boolean applyTamingSideEffects) {
        super.setTame(tame, applyTamingSideEffects);

        var maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        var attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        var moveSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);

        if (maxHealth != null) maxHealth.setBaseValue(tame ? 60.0D : 20.0D);
        if (attackDamage != null) attackDamage.setBaseValue(tame ? 5.0D : 2.0D);
        if (moveSpeed != null) moveSpeed.setBaseValue(0.3D);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        InteractionResult result = this.tryHealWithItem(player, stack);
        if (result == null) result = this.tryTameWithItem(player, stack);

        return result != null ? result : super.mobInteract(player, hand);
    }
}