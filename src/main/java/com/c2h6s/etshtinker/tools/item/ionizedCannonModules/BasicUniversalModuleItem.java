package com.c2h6s.etshtinker.tools.item.ionizedCannonModules;

import com.c2h6s.etshtinker.Items.ToolTipedItem;
import com.c2h6s.etshtinker.init.etshtinkerTab;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModule;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BasicUniversalModuleItem extends ToolTipedItem implements IIonizedCannonModuleItem {
    public final boolean isUnique;
    public BasicUniversalModuleItem(List<Component> list,boolean isUnique) {
        super(new Properties().tab(etshtinkerTab.TOOLS).stacksTo(1), list);
        this.isUnique = isUnique;
    }

    @Override
    public IIonizedCannonModule getModule() {
        return ()->isUnique;
    }

    @Override
    public void appendHoverText(ItemStack p_41421_, @Nullable Level p_41422_, List<Component> list, TooltipFlag p_41424_) {
        super.appendHoverText(p_41421_, p_41422_, list, p_41424_);
        if (getModule().isUnique())
            list.add(Component.literal("此模块只能安装一个").withStyle(ChatFormatting.RED));
        list.add(Component.literal("浓缩等离子重炮-通用模块").withStyle(style -> style.withColor(0xD8FF5E)));
    }
}
