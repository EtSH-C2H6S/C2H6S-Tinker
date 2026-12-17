package com.c2h6s.etshtinker.interfaces;

import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public interface IIonizedCannonModuleDisplay {
    void addTooltipsWithModuleInventory(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot moduleSlot);
}
