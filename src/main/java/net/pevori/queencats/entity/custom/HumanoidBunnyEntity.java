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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.pevori.queencats.config.QueenCatsConfig;
import net.pevori.queencats.entity.ModEntities;
import net.pevori.queencats.entity.variant.HumanoidBunnyVariant;
import net.pevori.queencats.item.ModItems;
import net.pevori.queencats.sound.ModSounds;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import static net.pevori.queencats.sound.ModSounds.soundEventByConfig;

public class HumanoidBunnyEntity extends HumanoidAnimalEntity implements GeoEntity {
    public static final String PEKORA_NAME = "pekora";

    private static final RawAnimation ANIM_SITTING = RawAnimation.begin().thenLoop("animation.humanoidbunny.sitting");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.humanoidbunny.walk");
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.humanoidbunny.idle");
    private static final RawAnimation ANIM_ATTACK =
            RawAnimation.begin().then("animation.humanoidbunny.attack", LoopType.PLAY_ONCE);

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    protected Item itemForTaming = ModItems.GOLDEN_WHEAT;
    protected Ingredient itemForHealing =
            Ingredient.of(Items.CARROT, Items.WHEAT, ModItems.GOLDEN_WHEAT, Items.GOLDEN_CARROT);

    protected HumanoidBunnyEntity(EntityType<? extends HumanoidAnimalEntity> entityType, Level level) {
        super(entityType, level);
    }

    public boolean isPekora() {
        return this.getName().getString().toLowerCase(Locale.ROOT).contains(PEKORA_NAME);
    }

    /* INTERACTION */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (this.isFood(stack)) {
            return super.mobInteract(player, hand);
        }

        boolean ownerNotSneaking = this.isTame() && this.isOwnedBy(player) && !player.isShiftKeyDown();

        DyeColor dye = stack.get(DataComponents.DYE);
        HumanoidBunnyVariant dyedVariant = dye == null ? null : variantForDye(dye);
        if (dyedVariant != null && this.isOwnedBy(player) && !player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
                this.setBunnyVariant(dyedVariant);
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

    @Nullable
    private static HumanoidBunnyVariant variantForDye(DyeColor dye) {
        return switch (dye) {
            case LIGHT_GRAY -> HumanoidBunnyVariant.COCOA;
            case WHITE -> HumanoidBunnyVariant.SNOW;
            case YELLOW -> HumanoidBunnyVariant.SUNDAY;
            case PINK -> HumanoidBunnyVariant.STRAWBERRY;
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

    /* GROWTH */
    public void startGrowth() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        var queen = ModEntities.QUEEN_BUNNY.create(serverLevel, EntitySpawnReason.CONVERSION);
        if (queen == null) return;

        queen.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
        queen.setNoAi(this.isNoAi());
        queen.setInventory(this.inventory);
        queen.setBunnyVariant(this.getBunnyVariant());

        if (this.hasCustomName()) {
            queen.setCustomName(this.getCustomName());
            queen.setCustomNameVisible(this.isCustomNameVisible());
        }

        queen.setPersistenceRequired();
        queen.setTame(true, true);
        queen.setOwnerReference(this.getOwnerReference());
        queen.setSitting(this.isSitting());
        serverLevel.addFreshEntity(queen);
        this.discard();
    }

    /* ANIMATIONS */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 0, this::predicate));
        controllers.add(new AnimationController<HumanoidBunnyEntity>("attackController", 0, test -> PlayState.STOP)
                .triggerableAnim("attack", ANIM_ATTACK));
    }

    private PlayState predicate(AnimationTest<HumanoidBunnyEntity> test) {
        if (this.isSitting()) return test.setAndContinue(ANIM_SITTING);
        if (test.isMoving()) return test.setAndContinue(ANIM_WALK);
        return test.setAndContinue(ANIM_IDLE);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.triggerAttackAnimation();
        }
        return hit;
    }

    public void triggerAttackAnimation() {
        if (!this.level().isClientSide()) {
            this.triggerAnim("attackController", "attack");
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    /* SOUNDS */
    @Override
    protected SoundEvent getAmbientSound() {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidBunnySounds, ModSounds.HUMANOID_BUNNY_AMBIENT);
    }

    @Override
    protected SoundEvent getEatingSound(ItemStack stack) {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidBunnySounds, ModSounds.HUMANOID_BUNNY_EAT);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidBunnySounds, ModSounds.HUMANOID_BUNNY_HURT);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidBunnySounds, ModSounds.HUMANOID_BUNNY_DEATH);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.RABBIT_JUMP, 0.15F, 1.0F);
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    /* VARIANTS */
    public HumanoidBunnyVariant getBunnyVariant() {
        return HumanoidBunnyVariant.byId(this.entityData.get(DATA_ID_TYPE_VARIANT) & 255);
    }

    public void setBunnyVariant(HumanoidBunnyVariant variant) {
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
        this.setBunnyVariant(Util.getRandom(HumanoidBunnyVariant.values(), this.random));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }
}