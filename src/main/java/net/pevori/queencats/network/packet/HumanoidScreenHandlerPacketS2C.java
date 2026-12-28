package net.pevori.queencats.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.pevori.queencats.QueenCats;

public record HumanoidScreenHandlerPacketS2C(int entityId) implements CustomPacketPayload {
    public static final Identifier HUMANOID_ANIMAL_ENTITY_ID =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_animal_entity_id");
    public static final CustomPacketPayload.Type<HumanoidScreenHandlerPacketS2C> ID = new CustomPacketPayload.Type<>(HUMANOID_ANIMAL_ENTITY_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, HumanoidScreenHandlerPacketS2C> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, HumanoidScreenHandlerPacketS2C::entityId,
            HumanoidScreenHandlerPacketS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
