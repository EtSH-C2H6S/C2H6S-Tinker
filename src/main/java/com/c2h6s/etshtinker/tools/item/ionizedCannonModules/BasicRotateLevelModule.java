package com.c2h6s.etshtinker.tools.item.ionizedCannonModules;

import com.c2h6s.etshtinker.Items.ToolTipedItem;
import com.c2h6s.etshtinker.init.etshtinkerTab;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonLevelModuleItem;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleDisplay;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.util.Vector2i;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BasicRotateLevelModule extends ToolTipedItem implements IIonizedCannonLevelModuleItem, IIonizedCannonModuleDisplay {
    protected final Map<Vector2i,Integer> basicBoostLevelMap;
    public BasicRotateLevelModule(Map<Vector2i,Integer> basicBoostLevelMap, List<Component> list) {
        super(new Properties().tab(etshtinkerTab.TOOLS).stacksTo(1),list);
        this.basicBoostLevelMap = basicBoostLevelMap;
    }

    @Override
    public Map<Vector2i,Integer> getBoostLevelMap() {
        return basicBoostLevelMap;
    }

    @Override
    public Map<Vector2i,Integer> getBoostLevelMap(int rotation) {
        int times = ((rotation % 4) + 4) % 4;
        if (times == 0) return basicBoostLevelMap;
        Map<Vector2i,Integer> rotated = new HashMap<>();
        for (Map.Entry<Vector2i,Integer> entry : basicBoostLevelMap.entrySet()){
            if (entry.getKey() == null || entry.getValue() == null) continue;
            int x = entry.getKey().x;
            int y = entry.getKey().y;
            for (int i = 0; i < times; i++) {
                int nx = -y;
                int ny = x;
                x = nx;
                y = ny;
            }
            rotated.put(new Vector2i(x,y),entry.getValue());
        }
        return rotated;
    }

    @Override
    public boolean canRotate() {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack p_41421_, @Nullable Level p_41422_, List<Component> list, TooltipFlag p_41424_) {
        list.add(Component.literal("置于模块栏内时：增加特定位置槽位的增幅等级").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(p_41421_,p_41422_,list,p_41424_);
        if (getModule().isUnique())
            list.add(Component.literal("此模块只能安装一个").withStyle(ChatFormatting.RED));
        list.add(Component.literal("浓缩等离子重炮-等级模块").withStyle(style -> style.withColor(0x52FFBA)));
    }

    @Override
    public void addTooltipsWithModuleInventory(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag, ToolStack tool, int boostLevel, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot moduleSlot) {
        this.appendHoverText(stack, level, list, tooltipFlag);
        list.add(Component.literal("在模块栏内右键以旋转").withStyle(ChatFormatting.GREEN));
        if (moduleSlot != null && !moduleSlot.isEmpty()) {
            String direction = switch (moduleSlot.rotation) {
                case 1 -> "下";
                case 2 -> "左";
                case 3 -> "上";
                default -> "右";
            };
            list.add(Component.literal("当前朝向："+direction).withStyle(ChatFormatting.GOLD));
        }
    }
}
