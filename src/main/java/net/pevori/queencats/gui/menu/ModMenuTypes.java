package net.pevori.queencats.gui.menu;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.pevori.queencats.QueenCats;
import net.pevori.queencats.network.packet.HumanoidScreenHandlerPacketS2C;

public class ModMenuTypes {
    public static final Identifier HUMANOID_ANIMAL_MENU_ID =
            Identifier.fromNamespaceAndPath(QueenCats.MOD_ID, "humanoid_animal_menu");

    public static final MenuType<HumanoidAnimalMenu> HUMANOID_ANIMAL_MENU =
            Registry.register(
                    BuiltInRegistries.MENU,
                    HUMANOID_ANIMAL_MENU_ID,
                    new ExtendedMenuType<>(
                            HumanoidAnimalMenu::new,
                            HumanoidScreenHandlerPacketS2C.PACKET_CODEC
                    )
            );

    public static void registerMenus() {
        QueenCats.LOGGER.info("Registering Menus for {}", QueenCats.MOD_ID);
    }
}