package com.c2h6s.etshtinker.init;

import com.c2h6s.etshtinker.etshtinker;
import com.c2h6s.etshtinker.menu.IonizedCannonModuleMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class etshtinkerMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, etshtinker.MOD_ID);

    public static final RegistryObject<MenuType<IonizedCannonModuleMenu>> IONIZED_CANNON_MODULES =
            MENUS.register("ionized_cannon_modules", () -> IForgeMenuType.create(IonizedCannonModuleMenu::new));
}
