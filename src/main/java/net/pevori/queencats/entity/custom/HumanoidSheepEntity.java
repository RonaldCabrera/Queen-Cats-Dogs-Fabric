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
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.pevori.queencats.config.QueenCatsConfig;
import net.pevori.queencats.entity.ModEntities;
import net.pevori.queencats.item.ModItems;
import net.pevori.queencats.sound.ModSounds;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

import static net.pevori.queencats.sound.ModSounds.soundEventByConfig;

public class HumanoidSheepEntity extends HumanoidAnimalEntity implements GeoEntity, Shearable {
    private static final String SHEARED_KEY = "Sheared";
    private static final String COLOR_KEY = "Color";

    private static final RawAnimation ANIM_SITTING = RawAnimation.begin().thenLoop("animation.humanoidsheep.sitting");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.humanoidsheep.walk");
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.humanoidsheep.idle");
    private static final RawAnimation ANIM_ATTACK =
            RawAnimation.begin().then("animation.humanoidsheep.attack", LoopType.PLAY_ONCE);

    private static final EntityDataAccessor<Byte> COLOR =
            SynchedEntityData.defineId(HumanoidSheepEntity.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Boolean> SHEARED =
            SynchedEntityData.defineId(HumanoidSheepEntity.class, EntityDataSerializers.BOOLEAN);

    public static final Map<DyeColor, ItemLike> DROPS =
            Util.make(Maps.newEnumMap(DyeColor.class), map -> {
                map.put(DyeColor.WHITE, Blocks.WOOL.white());
                map.put(DyeColor.ORANGE, Blocks.WOOL.orange());
                map.put(DyeColor.MAGENTA, Blocks.WOOL.magenta());
                map.put(DyeColor.LIGHT_BLUE, Blocks.WOOL.lightBlue());
                map.put(DyeColor.YELLOW, Blocks.WOOL.yellow());
                map.put(DyeColor.LIME, Blocks.WOOL.lime());
                map.put(DyeColor.PINK, Blocks.WOOL.pink());
                map.put(DyeColor.GRAY, Blocks.WOOL.gray());
                map.put(DyeColor.LIGHT_GRAY, Blocks.WOOL.lightGray());
                map.put(DyeColor.CYAN, Blocks.WOOL.cyan());
                map.put(DyeColor.PURPLE, Blocks.WOOL.purple());
                map.put(DyeColor.BLUE, Blocks.WOOL.blue());
                map.put(DyeColor.BROWN, Blocks.WOOL.brown());
                map.put(DyeColor.GREEN, Blocks.WOOL.green());
                map.put(DyeColor.RED, Blocks.WOOL.red());
                map.put(DyeColor.BLACK, Blocks.WOOL.black());
            });

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    protected Item itemForTaming = ModItems.GOLDEN_WHEAT;
    protected Ingredient itemForHealing = Ingredient.of(Items.WHEAT, ModItems.GOLDEN_WHEAT);

    // No initializers: registerGoals() runs inside the superclass constructor.
    private int eatGrassTimer;
    private EatBlockGoal eatGrassGoal;

    protected HumanoidSheepEntity(EntityType<? extends HumanoidAnimalEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.eatGrassGoal = new EatBlockGoal(this);
        this.goalSelector.addGoal(5, this.eatGrassGoal);
        super.registerGoals();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        this.eatGrassTimer = this.eatGrassGoal.getEatAnimationTick();
        super.customServerAiStep(level);
    }

    @Override
    public void aiStep() {
        if (this.level().isClientSide()) {
            this.eatGrassTimer = Math.max(0, this.eatGrassTimer - 1);
        }
        super.aiStep();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        PrincessSheepEntity child = ModEntities.PRINCESS_SHEEP.create(level, EntitySpawnReason.BREEDING);
        if (child != null) {
            DyeColor first = this.getColor();
            DyeColor second = otherParent instanceof HumanoidSheepEntity sheep ? sheep.getColor() : first;
            child.setColor(DyeColor.getMixedColor(level, first, second));
        }
        return child;
    }

    /* INTERACTION */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        Level level = this.level();
        ItemStack stack = player.getItemInHand(hand);

        if (this.isFood(stack)) {
            return super.mobInteract(player, hand);
        }

        DyeColor dye = stack.get(DataComponents.DYE);
        if (dye != null && (!this.isTame() || this.isOwnedBy(player))) {
            if (this.getColor() == dye) return InteractionResult.PASS;

            if (!player.getAbilities().instabuild && !level.isClientSide()) {
                stack.shrink(1);
            }
            level.playSound(player, this, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            this.setColor(dye);
            return InteractionResult.CONSUME;
        }

        if (stack.is(Items.SHEARS)) {
            if (level instanceof ServerLevel serverLevel && this.readyForShearing()) {
                this.shear(serverLevel, SoundSource.PLAYERS, stack);
                this.gameEvent(GameEvent.SHEAR, player);
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.CONSUME;
        }

        // Leave armor for the base class to equip instead of toggling sit.
        boolean equippingArmor = this.hasArmorSlot() && !this.hasArmorInSlot() && this.isValidArmor(stack);

        if (this.isTame() && this.isOwnedBy(player) && !player.isShiftKeyDown() && !equippingArmor
                && !level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
            this.setSitting(!this.isSitting());
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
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

    @Nullable
    protected InteractionResult tryGrowthWithItem(Player player, ItemStack stack) {
        if (!stack.is(this.itemForGrowth) || !this.isTame() || !this.isOwnedBy(player)
                || player.isShiftKeyDown()) {
            return null;
        }

        if (!this.level().isClientSide()) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.startGrowth();
        }
        return InteractionResult.CONSUME;
    }

    /* GROWTH */
    public void startGrowth() {
        if (this.level().isClientSide()) return;

        this.convertTo(ModEntities.QUEEN_SHEEP, ConversionParams.single(this, false, true), queen -> {
            queen.setInventory(this.inventory);
            queen.setColor(this.getColor());
            queen.setTame(true, true);
            queen.setOwnerReference(this.getOwnerReference());
            queen.setSitting(this.isSitting());
            queen.setPersistenceRequired();
        });
    }

    /* COLOR */
    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(COLOR) & 0xF);
    }

    public void setColor(DyeColor color) {
        byte b = this.entityData.get(COLOR);
        this.entityData.set(COLOR, (byte) (b & 0xF0 | color.getId() & 0xF));
    }

    public static float[] getRgbColor(DyeColor color) {
        if (color == DyeColor.WHITE) {
            return new float[]{0.9019608F, 0.9019608F, 0.9019608F};
        }
        int argb = color.getTextureDiffuseColor();
        float r = ((argb >> 16) & 0xFF) / 255.0F;
        float g = ((argb >> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        return new float[]{r * 0.75F, g * 0.75F, b * 0.75F};
    }

    public static DyeColor generateDefaultColor(RandomSource random) {
        int i = random.nextInt(100);
        if (i < 5) return DyeColor.BLACK;
        if (i < 10) return DyeColor.GRAY;
        if (i < 15) return DyeColor.LIGHT_GRAY;
        if (i < 18) return DyeColor.BROWN;
        if (random.nextInt(500) == 0) return DyeColor.PINK;
        return DyeColor.WHITE;
    }

    /* SHEARING */
    @Override
    public void shear(ServerLevel level, SoundSource source, ItemStack shears) {
        level.playSound(null, this, this.getShearSound(), source, 1.0F, 1.0F);
        this.setSheared(true);

        int count = 1 + this.random.nextInt(3);
        ItemLike wool = DROPS.get(this.getColor());

        for (int i = 0; i < count; ++i) {
            ItemEntity drop = this.spawnAtLocation(level, new ItemStack(wool));
            if (drop == null) continue;

            drop.setDeltaMovement(drop.getDeltaMovement().add(
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.1F,
                    this.random.nextFloat() * 0.05F,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.1F));
        }
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isSheared();
    }

    public boolean isSheared() {
        return this.entityData.get(SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.entityData.set(SHEARED, sheared);
    }

    @Override
    public void ate() {
        super.ate();
        this.setSheared(false);
    }

    /* ANIMATIONS */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 0, this::predicate));
        controllers.add(new AnimationController<HumanoidSheepEntity>("attackController", 0, test -> PlayState.STOP)
                .triggerableAnim("attack", ANIM_ATTACK));
    }

    private PlayState predicate(AnimationTest<HumanoidSheepEntity> test) {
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
        return soundEventByConfig(QueenCatsConfig.enableHumanoidSheepSounds, ModSounds.HUMANOID_SHEEP_AMBIENT);
    }

    @Override
    protected SoundEvent getEatingSound(ItemStack stack) {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidSheepSounds, ModSounds.HUMANOID_SHEEP_EAT);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidSheepSounds, ModSounds.HUMANOID_SHEEP_HURT);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return soundEventByConfig(QueenCatsConfig.enableHumanoidSheepSounds, ModSounds.HUMANOID_SHEEP_DEATH);
    }

    protected SoundEvent getShearSound() {
        return QueenCatsConfig.enableHumanoidSheepSounds ? ModSounds.HUMANOID_SHEEP_SHEAR : SoundEvents.SHEEP_SHEAR;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SHEEP_STEP, 0.15F, 1.0F);
    }

    /* DATA */
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHEARED, false);
        builder.define(COLOR, (byte) 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean(SHEARED_KEY, this.isSheared());
        output.putInt(COLOR_KEY, this.getColor().getId());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSheared(input.getBooleanOr(SHEARED_KEY, false));
        this.setColor(DyeColor.byId(input.getIntOr(COLOR_KEY, 0)));
        input.read("isSitting", Codec.BOOL).ifPresent(this::setSitting);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        this.setColor(generateDefaultColor(level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }
}