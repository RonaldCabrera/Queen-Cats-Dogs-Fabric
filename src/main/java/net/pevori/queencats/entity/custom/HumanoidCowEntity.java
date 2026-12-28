package net.pevori.queencats.entity.custom;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.pevori.queencats.config.QueenCatsConfig;
import net.pevori.queencats.entity.variant.HumanoidCowVariant;
import net.pevori.queencats.item.ModItems;
import net.pevori.queencats.sound.ModSounds;
import org.jetbrains.annotations.Nullable;

import static net.pevori.queencats.sound.ModSounds.soundEventByConfig;

public class HumanoidCowEntity extends HumanoidAnimalEntity implements GeoEntity {
    private static final RawAnimation ANIM_SITTING = RawAnimation.begin().thenLoop("animation.humanoidcow.sitting");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.humanoidcow.walk");
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.humanoidcow.idle");
    private static final RawAnimation ANIM_ATTACK =
            RawAnimation.begin().then("animation.humanoidcow.attack", LoopType.PLAY_ONCE);

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    protected Item itemForTaming = ModItems.GOLDEN_WHEAT;
    protected Ingredient itemForHealing = Ingredient.of(Items.WHEAT, ModItems.GOLDEN_WHEAT);

    protected HumanoidCowEntity(EntityType<? extends HumanoidAnimalEntity> entityType, Level level) {
        super(entityType, level);
    }

    public boolean isMilkableVariant() {
        return !this.isStewableVariant();
    }

    public boolean isStewableVariant() {
        HumanoidCowVariant variant = this.getCowVariant();
        return variant == HumanoidCowVariant.MOOSHROOM || variant == HumanoidCowVariant.MOOBLOOM;
    }

    /* INTERACTION */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (this.isFood(stack)) {
            return super.mobInteract(player, hand);
        }

        boolean ownerNotSneaking = this.isTame() && this.isOwnedBy(player) && !player.isShiftKeyDown();

        if (this.isTame() && this.isOwnedBy(player) && !this.isBaby()) {
            if (stack.is(Items.BOWL) && this.isStewableVariant()) {
                return this.fillContainer(player, hand, stack, Items.MUSHROOM_STEW);
            }
            if (stack.is(Items.BUCKET) && this.isMilkableVariant()) {
                return this.fillContainer(player, hand, stack, Items.MILK_BUCKET);
            }
        }

        DyeColor dye = stack.get(DataComponents.DYE);
        HumanoidCowVariant dyedVariant = dye == null ? null : variantForDye(dye);
        if (dyedVariant != null && ownerNotSneaking) {
            if (!this.level().isClientSide()) {
                this.setCowVariant(dyedVariant);
                this.setPersistenceRequired();
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.CONSUME;
        }

        // Leave armor for the base class to equip instead of toggling sit.
        boolean equippingArmor = this.hasArmorSlot() && !this.hasArmorInSlot() && this.isValidArmor(stack);

        if (ownerNotSneaking && !equippingArmor && !this.level().isClientSide() && hand == InteractionHand.MAIN_HAND) {
            this.setSitting(!this.isSitting());
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    private InteractionResult fillContainer(Player player, InteractionHand hand, ItemStack stack, Item filled) {
        if (!this.level().isClientSide()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(filled), false));
            this.playSound(this.getMilkingSound(), 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    private static HumanoidCowVariant variantForDye(DyeColor dye) {
        return switch (dye) {
            case BLACK -> HumanoidCowVariant.COFFEE;
            case WHITE -> HumanoidCowVariant.MILKSHAKE;
            case RED -> HumanoidCowVariant.MOOSHROOM;
            case YELLOW -> HumanoidCowVariant.MOOBLOOM;
            case BROWN -> HumanoidCowVariant.WOOLY;
            default -> null;
        };
    }

    @Nullable
    protected InteractionResult tryTameWithItem(Player player, ItemStack stack) {
        if (!stack.is(this.itemForTaming) || this.isTame()) return null;
        if (this.level().isClientSide()) return InteractionResult.CONSUME;

        this.playSound(this.getEatingSound(stack), 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        this.tryTame(player);
        this.setPersistenceRequired();
        return InteractionResult.SUCCESS;
    }

    @Nullable
    protected InteractionResult tryHealWithItem(Player player, ItemStack stack) {
        if (!this.itemForHealing.test(stack) || !this.isTame() || player.isShiftKeyDown()
                || this.getHealth() >= this.getMaxHealth()) {
            return null;
        }
        if (this.level().isClientSide()) return InteractionResult.CONSUME;

        this.playSound(this.getEatingSound(stack), 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        this.heal(10.0F);
        return InteractionResult.SUCCESS;
    }

    /* ANIMATIONS */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 0, this::predicate));
        controllers.add(new AnimationController<HumanoidCowEntity>("attackController", 0, test -> PlayState.STOP)
                .triggerableAnim("attack", ANIM_ATTACK));
    }

    private PlayState predicate(AnimationTest<HumanoidCowEntity> test) {
        if (this.isSitting()) return test.setAndContinue(ANIM_SITTING);
        if (test.isMoving()) return test.setAndContinue(ANIM_WALK);
        return test.setAndContinue(ANIM_IDLE);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.triggerAnim("attackController", "attack");
        }
        return hit;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    /* SOUNDS */
    @Override
    protected SoundEvent getAmbientSound() {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidCowSounds, ModSounds.HUMANOID_COW_AMBIENT);
    }

    @Override
    protected SoundEvent getEatingSound(ItemStack stack) {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidCowSounds, ModSounds.HUMANOID_COW_EAT);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidCowSounds, ModSounds.HUMANOID_COW_HURT);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidCowSounds, ModSounds.HUMANOID_COW_DEATH);
    }

    protected SoundEvent getMilkingSound() {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidCowSounds, ModSounds.HUMANOID_COW_MILK);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP.value(), 0.15F, 1.0F);
    }

    /* VARIANTS */
    public HumanoidCowVariant getCowVariant() {
        return HumanoidCowVariant.byId(this.entityData.get(DATA_ID_TYPE_VARIANT) & 255);
    }

    public void setCowVariant(HumanoidCowVariant variant) {
        this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("isSitting", Codec.BOOL).ifPresent(this::setSitting);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        this.setCowVariant(Util.getRandom(HumanoidCowVariant.values(), this.random));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }
}