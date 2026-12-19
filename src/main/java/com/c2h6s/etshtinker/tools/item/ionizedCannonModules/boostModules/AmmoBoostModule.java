package com.c2h6s.etshtinker.tools.item.ionizedCannonModules.boostModules;

import com.c2h6s.etshtinker.interfaces.IIonizedCannonBoostModule;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class AmmoBoostModule implements IIonizedCannonBoostModule {
    @Override
    public boolean isUnique() {
        return false;
    }

    @Override
    public boolean isCompactableTo(IToolStackView tool, IIonizedCannonMainModule mainModule, IonizedCannon.IonizedCannonModuleSlot mainModuleSlot, IonizedCannon.IonizedCannonModuleInventory inventory) {
        return mainModule.getMagazineSize(0) > 0;
    }

    @Override
    public float getBoost(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot moduleSlot, String key, float baseValue, float value) {
        if (moduleSlot.boostLevel>=0) {
            if (key.equals(KEY_AMMO))
                return value + 1 + moduleSlot.boostLevel;
            if (key.equals(KEY_FLUID)&&moduleSlot.boostLevel>0)
                return value + 0.1f * baseValue * moduleSlot.boostLevel;
        }
        return value;
    }

    @Override
    public void getBoostedExtraTooltips(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot moduleSlot) {
        if (inventory!=null&&moduleSlot!=null&&moduleSlot.boostLevel>=0){
            list.add(Component.literal("弹仓容量：+"+getBoost(tool,inventory,moduleSlot,KEY_AMMO,0,0))
                    .withStyle(style -> style.withColor(0xFF7E00)));
            if (boostLevel>0){
                list.add(Component.literal("流体消耗：+"+0.1f*boostLevel+"%")
                        .withStyle(style -> style.withColor(0xCF6600)));
            }
        }
    }
}
