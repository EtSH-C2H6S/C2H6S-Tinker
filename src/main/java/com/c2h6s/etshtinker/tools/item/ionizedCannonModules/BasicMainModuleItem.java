package com.c2h6s.etshtinker.tools.item.ionizedCannonModules;

import com.c2h6s.etshtinker.Items.ToolTipedItem;
import com.c2h6s.etshtinker.init.etshtinkerTab;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleDisplay;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModuleItem;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class BasicMainModuleItem extends ToolTipedItem implements IIonizedCannonMainModuleItem, IIonizedCannonModuleDisplay {
    final IIonizedCannonMainModule moduleType;
    public BasicMainModuleItem(IIonizedCannonMainModule moduleType, List<Component> list) {
        super(new Properties().tab(etshtinkerTab.TOOLS).stacksTo(1),list);
        this.moduleType = moduleType;
    }

    @Override
    public IIonizedCannonMainModule getMainModule() {
        return moduleType;
    }

    @Override
    public void appendHoverText(ItemStack p_41421_, @Nullable Level p_41422_, List<Component> list, TooltipFlag p_41424_) {
        this.addTooltipsWithModuleInventory(p_41421_,p_41422_,list,p_41424_,null,0,null,null);
    }



    public static String isOrNo(boolean b){
        return b?"是":"否";
    }

    @Override
    public void addTooltipsWithModuleInventory(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory,@Nullable IonizedCannon.IonizedCannonModuleSlot moduleSlot) {
        super.appendHoverText(stack, level, list, tooltipFlag);
        if (inventory==null||moduleSlot==null){
            boolean needCharging = moduleType.needCharging();
            boolean hasMagazine = moduleType.hasMagazine();
            boolean isAutoFire = moduleType.isAutoFire();
            list.add(Component.literal("伤害倍率：" + String.format("%.2f",moduleType.getDamageMultiplier(boostLevel)) + "x")
                    .withStyle(style -> style.withColor(0xFF7E00)));
            list.add(Component.literal("流体消耗：" + String.format("%.2f",moduleType.getFluidMultiplier(boostLevel)) + "x")
                    .withStyle(style -> style.withColor(0xCF6600)));
            list.add(Component.literal("射程范围：" + String.format("%.2f",moduleType.getLength(boostLevel)) + "x")
                    .withStyle(style -> style.withColor(0xFF7E00)));
            list.add(Component.literal("冷却速度：" + String.format("%.2f",moduleType.getCooldownSpeed(boostLevel)) + "x")
                    .withStyle(style -> style.withColor(0xCF6600)));

            list.add(Component.literal("需要蓄力：" + isOrNo(needCharging)).withStyle(ChatFormatting.YELLOW));
            if (needCharging) {
                list.add(Component.literal(" ├蓄力速度：" + String.format("%.2f",moduleType.getChargeSpeed(boostLevel)) + "x")
                        .withStyle(ChatFormatting.GOLD));
                list.add(Component.literal(" └自动开火：" + isOrNo(isAutoFire))
                        .withStyle(isAutoFire ? ChatFormatting.GREEN : ChatFormatting.RED));
            }

            list.add(Component.literal("多发兼容：" + isOrNo(hasMagazine)).withStyle(ChatFormatting.YELLOW));
            if (hasMagazine)
                list.add(Component.literal(" └弹仓容量：" + moduleType.getMagazineSize(boostLevel) + "发")
                        .withStyle(ChatFormatting.GOLD));
        }
        else {
            boolean needCharging = moduleType.needCharging(tool, inventory, moduleSlot);
            boolean hasMagazine = moduleType.hasMagazine(tool, inventory, moduleSlot);
            boolean isAutoFire = moduleType.isAutoFire(tool, inventory, moduleSlot);
            list.add(Component.literal("伤害倍率：" + String.format("%.2f",moduleType.getDamageMultiplier(tool, inventory, moduleSlot)) + "x")
                    .withStyle(style -> style.withColor(0xFF7E00)));
            list.add(Component.literal("流体消耗：" + String.format("%.2f",moduleType.getFluidMultiplier(tool, inventory, moduleSlot)) + "x")
                    .withStyle(style -> style.withColor(0xCF6600)));
            list.add(Component.literal("射程范围：" + String.format("%.2f",moduleType.getLength(tool, inventory, moduleSlot)) + "x")
                    .withStyle(style -> style.withColor(0xFF7E00)));
            list.add(Component.literal("冷却速度：" + String.format("%.2f",moduleType.getCooldownSpeed(tool, inventory, moduleSlot)) + "x")
                    .withStyle(style -> style.withColor(0xCF6600)));

            list.add(Component.literal("需要蓄力：" + isOrNo(needCharging)).withStyle(ChatFormatting.YELLOW));
            if (needCharging) {
                list.add(Component.literal(" ├蓄力速度：" + String.format("%.2f",moduleType.getChargeSpeed(tool, inventory, moduleSlot)) + "x")
                        .withStyle(ChatFormatting.GOLD));
                list.add(Component.literal(" └自动开火：" + isOrNo(isAutoFire))
                        .withStyle(isAutoFire ? ChatFormatting.GREEN : ChatFormatting.RED));
            }

            list.add(Component.literal("多发兼容：" + isOrNo(hasMagazine)).withStyle(ChatFormatting.YELLOW));
            if (hasMagazine)
                list.add(Component.literal(" └弹仓容量：" + moduleType.getMagazineSize(tool, inventory, moduleSlot) + "发")
                        .withStyle(ChatFormatting.GOLD));
        }
        list.add(Component.literal("此模块只能安装一个").withStyle(ChatFormatting.RED));
        list.add(Component.literal("浓缩等离子重炮-主要模块").withStyle(style -> style.withColor(0x9686FF)));
    }
}
