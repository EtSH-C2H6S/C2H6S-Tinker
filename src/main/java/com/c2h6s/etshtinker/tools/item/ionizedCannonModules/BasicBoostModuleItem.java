package com.c2h6s.etshtinker.tools.item.ionizedCannonModules;

import com.c2h6s.etshtinker.Items.ToolTipedItem;
import com.c2h6s.etshtinker.init.etshtinkerTab;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonBoostModule;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonBoostModuleItem;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleDisplay;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class BasicBoostModuleItem extends ToolTipedItem implements IIonizedCannonBoostModuleItem, IIonizedCannonModuleDisplay {
    final IIonizedCannonBoostModule boostModuleType;
    public BasicBoostModuleItem(IIonizedCannonBoostModule boostModuleType, List<Component> list) {
        super(new Properties().tab(etshtinkerTab.TOOLS).stacksTo(1),list);
        this.boostModuleType = boostModuleType;
    }

    @Override
    public IIonizedCannonBoostModule getBoostModule() {
        return boostModuleType;
    }

    @Override
    public void appendHoverText(ItemStack p_41421_, @Nullable Level p_41422_, List<Component> list, TooltipFlag p_41424_) {
        this.addTooltipsWithModuleInventory(p_41421_,p_41422_,list,p_41424_,null,0,null,null);
    }

    @Override
    public void addTooltipsWithModuleInventory(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot moduleSlot) {
        super.appendHoverText(stack, level, list, tooltipFlag);
        getBoostModule().getBoostedExtraTooltips(stack,level,list,tooltipFlag,tool,boostLevel,inventory,moduleSlot);
        if (getBoostModule().isUnique())
            list.add(Component.literal("此模块只能安装一个").withStyle(ChatFormatting.RED));
        list.add(Component.literal("浓缩等离子重炮-强化模块").withStyle(style -> style.withColor(0x80AEFF)));
    }
}
