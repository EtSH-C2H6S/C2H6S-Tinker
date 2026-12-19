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

public class DamageBoostModule implements IIonizedCannonBoostModule {
    @Override
    public boolean isUnique() {
        return false;
    }

    @Override
    public boolean isCompactableTo(IToolStackView tool, IIonizedCannonMainModule mainModule, IonizedCannon.IonizedCannonModuleSlot mainModuleSlot, IonizedCannon.IonizedCannonModuleInventory inventory) {
        return true;
    }

    @Override
    public float getBoost(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot moduleSlot, String key, float baseValue, float value) {
        if (moduleSlot.boostLevel>=0) {
            if (key.equals(KEY_DAMAGE))
                return value + 0.1f + 0.05f * baseValue * moduleSlot.boostLevel;
            if (key.equals(KEY_FLUID))
                return value + (moduleSlot.boostLevel+1) * 0.05f * baseValue;
        }
        return value;
    }
    @Override
    public void getBoostedExtraTooltips(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot moduleSlot) {
        if (inventory!=null&&moduleSlot!=null){
            if (moduleSlot.boostLevel>=0) {
                list.add(Component.literal("伤害倍率：+" + 0.1f + "x")
                        .withStyle(style -> style.withColor(0xFF7E00)));
                list.add(Component.literal("伤害倍率：+" + 5 * boostLevel + "%")
                        .withStyle(style -> style.withColor(0xFF7E00)));
                list.add(Component.literal("流体消耗：+"+ 5 * (boostLevel+1) +"%")
                        .withStyle(style -> style.withColor(0xCF6600)));
            }
        } else {
            list.add(Component.literal("伤害倍率：+"+0.1f+"x")
                    .withStyle(style -> style.withColor(0xFF7E00)));
            list.add(Component.literal("流体消耗：+"+5+"%")
                    .withStyle(style -> style.withColor(0xFF7E00)));
        }
    }
}
