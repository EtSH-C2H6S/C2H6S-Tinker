package com.c2h6s.etshtinker.interfaces;

import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public interface IIonizedCannonBoostModule extends IIonizedCannonModule {
    boolean isCompactableTo(IToolStackView tool,IIonizedCannonMainModule mainModule,IonizedCannon.IonizedCannonModuleSlot mainModuleSlot, IonizedCannon.IonizedCannonModuleInventory inventory);
    float getBoost(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot moduleSlot, String key, float baseValue, float value);
    void getBoostedExtraTooltips(ItemStack stack,@Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory,@Nullable IonizedCannon.IonizedCannonModuleSlot moduleSlot);
    String KEY_DAMAGE = "damageMul";
    String KEY_CHARGE = "chargeSpeed";
    String KEY_AMMO = "ammo";
    String KEY_FLUID = "fluidConsumption";
    String KEY_COOLDOWN = "cooldownSpeed";
    String KEY_LENGTH = "length";
    String KEY_AUTOFIRE = "autoFire";
}
