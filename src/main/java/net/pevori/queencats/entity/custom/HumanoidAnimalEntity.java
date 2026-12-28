package net.pevori.queencats.entity.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.pevori.queencats.entity.variant.HumanoidAnimalVariant;
import net.pevori.queencats.gui.menu.HumanoidAnimalMenu;
import net.pevori.queencats.item.ModItems;
import net.pevori.queencats.network.packet.HumanoidScreenHandlerPacketS2C;
import org.jetbrains.annotations.Nullable;

public abstract class HumanoidAnimalEntity extends TamableAnimal
        implements HasCustomInventoryScreen, ExtendedMenuProvider<HumanoidScreenHandlerPacketS2C> {
    public static final int ARMOR_SLOT = 0;
    public static final int DEFAULT_INVENTORY_SIZE = 19;

    protected static final String INVENTORY_KEY = "Humanoid_Animal_Inventory";
    protected static final String ARMOR_KEY = "Humanoid_Animal_Armor_Item";
    protected static final String SLOT_KEY = "Humanoid_Animal_Inventory_Slot";
    protected static final String SITTING_KEY = "Sitting";
    protected static final String VARIANT_KEY = "Variant";

    private record SlotStack(int slot, ItemStack stack) {
        static final Codec<SlotStack> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf(SLOT_KEY).forGetter(SlotStack::slot),
                ItemStack.MAP_CODEC.forGetter(SlotStack::stack)
        ).apply(i, SlotStack::new));
    }

    protected static final EntityDataAccessor<Boolean> SITTING =
            SynchedEntityData.defineId(HumanoidAnimalEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT =
            SynchedEntityData.defineId(HumanoidAnimalEntity.class, EntityDataSerializers.INT);

    protected SimpleContainer inventory;
    protected Item itemForGrowth = ModItems.KEMOMIMI_POTION;

    protected HumanoidAnimalEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.inventory = createSyncedContainer(this.getInventorySize());
        this.getNavigation().setCanOpenDoors(true);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SITTING, false);
        builder.define(DATA_ID_TYPE_VARIANT, 0);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) {
            return super.mobInteract(player, hand);
        }

        ItemStack heldStack = player.getItemInHand(hand);

        if (this.isOwnedBy(player)) {
            if (this.hasArmorSlot() && !this.hasArmorInSlot() && this.isValidArmor(heldStack)) {
                this.equipArmor(player, heldStack);
                return InteractionResult.SUCCESS;
            }

            if (player.isShiftKeyDown()) {
                player.openMenu(this);
                return InteractionResult.SUCCESS;
            }
        }

        boolean wasFood = this.isFood(heldStack);
        InteractionResult result = super.mobInteract(player, hand);

        if (wasFood && result.consumesAction()) {
            this.playSound(this.getEatingSound(heldStack), 1.0F, 1.0F);
        }

        return result;
    }

    @Override
    public boolean wantsToAttack(LivingEntity entity, LivingEntity owner) {
        if (entity instanceof Creeper || entity instanceof Ghast) return false;
        if (entity instanceof HumanoidAnimalEntity humanoid) {
            return !humanoid.isTame() || humanoid.getOwner() != owner;
        }
        if (entity instanceof Player target && owner instanceof Player attacker
                && !attacker.canHarmPlayer(target)) return false;
        if (entity instanceof AbstractHorse horse && horse.isTamed()) return false;
        return !(entity instanceof TamableAnimal tamable) || !tamable.isTame();
    }

    @Override
    public float getAgeScale() {
        return 1.0F;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.KEMOMIMI_POTION);
    }

    protected SoundEvent getEatingSound(ItemStack stack) {
        return SoundEvents.GENERIC_EAT.value();
    }

    protected void tryTame(Player player) {
        this.tame(player);
        this.navigation.stop();
        this.setTarget(null);
        this.setSitting(true);
        this.level().broadcastEntityEvent(this, (byte) 7);
        this.setHealth(this.getMaxHealth());
    }

    /* ARMOR */
    public boolean hasArmorSlot() {
        return !this.isBaby();
    }

    public boolean hasArmorInSlot() {
        return this.hasItemInSlot(EquipmentSlot.CHEST);
    }

    public boolean isValidArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
    }

    public void equipArmor(Player player, ItemStack stack) {
        if (this.level().isClientSide() || !this.isValidArmor(stack)) return;

        ItemStack equipped = stack.copyWithCount(1);
        this.inventory.setItem(ARMOR_SLOT, equipped);
        this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.5F, 1.0F);

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    public void equipArmor(ItemStack stack) {
        if (this.level().isClientSide()) return;

        if (stack.isEmpty()) {
            this.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        } else if (this.isValidArmor(stack)) {
            this.applyChestArmor(stack);
        }
    }

    private void applyChestArmor(ItemStack stack) {
        this.setItemSlot(EquipmentSlot.CHEST, stack);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
    }

    /* INVENTORY */
    public int getInventorySize() {
        return DEFAULT_INVENTORY_SIZE;
    }

    public SimpleContainer getInventory() {
        if (this.inventory == null) {
            this.inventory = createSyncedContainer(this.getInventorySize());
        }
        return this.inventory;
    }

    public void setInventory(Container incoming) {
        int limit = Math.min(this.inventory.getContainerSize(), incoming.getContainerSize());
        for (int slot = 0; slot < limit; ++slot) {
            this.inventory.setItem(slot, incoming.getItem(slot).copy());
        }
    }

    protected void updateInventory() {
        SimpleContainer previous = this.inventory;
        int newSize = this.getInventorySize();
        SimpleContainer next = createSyncedContainer(newSize);

        if (previous != null) {
            for (int slot = 0; slot < previous.getContainerSize(); ++slot) {
                ItemStack stack = previous.getItem(slot);
                if (stack.isEmpty()) continue;

                if (slot < newSize) {
                    next.setItem(slot, stack.copy());
                } else if (this.level() instanceof ServerLevel serverLevel) {
                    this.spawnAtLocation(serverLevel, stack);
                }
            }
        }

        this.inventory = next;
        this.syncInventoryToFlags();
    }

    private SimpleContainer createSyncedContainer(int size) {
        return new SimpleContainer(size) {
            @Override
            public void setChanged() {
                super.setChanged();
                HumanoidAnimalEntity.this.onInventoryChanged(this);
            }
        };
    }

    protected void onInventoryChanged(Container container) {
        this.syncInventoryToFlags();
    }

    public void syncInventoryToFlags() {
        if (this.level().isClientSide() || this.inventory == null) return;

        ItemStack armorStack = this.inventory.getItem(ARMOR_SLOT);
        if (this.hasArmorSlot() && this.isValidArmor(armorStack)) {
            this.applyChestArmor(armorStack);
        } else {
            this.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        }
    }

    @Override
    protected void dropEquipment(ServerLevel level) {
        super.dropEquipment(level);
        if (this.inventory == null) return;

        for (int slot = 0; slot < this.inventory.getContainerSize(); ++slot) {
            ItemStack stack = this.inventory.getItem(slot);
            if (!stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                this.spawnAtLocation(level, stack);
            }
        }
    }

    /* SAVE DATA */
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putBoolean(SITTING_KEY, this.isSitting());
        output.putInt(VARIANT_KEY, this.getTypeVariant());

        ItemStack armorStack = this.inventory.getItem(ARMOR_SLOT);
        if (!armorStack.isEmpty()) {
            output.store(ARMOR_KEY, ItemStack.CODEC, armorStack);
        }

        ValueOutput.TypedOutputList<SlotStack> list = output.list(INVENTORY_KEY, SlotStack.CODEC);
        for (int slot = 1; slot < this.inventory.getContainerSize(); ++slot) {
            ItemStack stack = this.inventory.getItem(slot);
            if (!stack.isEmpty()) {
                list.add(new SlotStack(slot, stack));
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);

        this.setSitting(input.getBooleanOr(SITTING_KEY, false));
        this.entityData.set(DATA_ID_TYPE_VARIANT, input.getIntOr(VARIANT_KEY, 0) & 255);

        input.read(ARMOR_KEY, ItemStack.CODEC)
                .filter(this::isValidArmor)
                .ifPresent(stack -> this.inventory.setItem(ARMOR_SLOT, stack));

        for (SlotStack entry : input.listOrEmpty(INVENTORY_KEY, SlotStack.CODEC)) {
            if (entry.slot() >= 1 && entry.slot() < this.inventory.getContainerSize()) {
                this.inventory.setItem(entry.slot(), entry.stack());
            }
        }
    }

    /* MENU */
    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new HumanoidAnimalMenu(syncId, playerInventory,
                new HumanoidScreenHandlerPacketS2C(this.getId()));
    }

    @Override
    public HumanoidScreenHandlerPacketS2C getScreenOpeningData(ServerPlayer player) {
        return new HumanoidScreenHandlerPacketS2C(this.getId());
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
    }

    /* SITTING AND VARIANT */
    public void setSitting(boolean sitting) {
        this.entityData.set(SITTING, sitting);
        this.setOrderedToSit(sitting);
    }

    public boolean isSitting() {
        return this.entityData.get(SITTING);
    }

    public HumanoidAnimalVariant getVariant() {
        return HumanoidAnimalVariant.byId(this.getTypeVariant() & 255);
    }

    private int getTypeVariant() {
        return this.entityData.get(DATA_ID_TYPE_VARIANT);
    }

    public void setVariant(HumanoidAnimalVariant variant) {
        this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
    }
}