package com.c2h6s.etshtinker.client.event;

import com.c2h6s.etshtinker.client.render.LevelModulePreviewRenderer;
import com.c2h6s.etshtinker.client.screen.IonizedCannonModuleScreen;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonLevelModuleItem;
import com.c2h6s.etshtinker.util.Vector2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

import static com.c2h6s.etshtinker.etshtinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
public class LevelModuleTooltipPreview {
    @SubscribeEvent
    public static void onRenderTooltipPre(RenderTooltipEvent.Pre event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof IIonizedCannonLevelModuleItem level)) return;
        Font font = event.getFont();
        if (font == null || event.getComponents().isEmpty()) return;
        int maxWidth = 0;
        int totalHeight = event.getComponents().size() == 1 ? -2 : 0;
        for (ClientTooltipComponent component : event.getComponents()) {
            maxWidth = Math.max(maxWidth, component.getWidth(font));
            totalHeight += component.getHeight();
        }
        if (maxWidth <= 0 || totalHeight <= 0) return;
        int tooltipX = event.getX() + 12;
        if (tooltipX + maxWidth > event.getScreenWidth()) {
            tooltipX -= 28 + maxWidth;
        }
        int tooltipY = event.getY() - 12;
        if (tooltipY + totalHeight + 6 > event.getScreenHeight()) {
            tooltipY = event.getScreenHeight() - totalHeight - 6;
        }
        int rotation = 0;
        if (Minecraft.getInstance().screen instanceof IonizedCannonModuleScreen moduleScreen) {
            rotation = moduleScreen.getHoveredModuleRotation(stack);
        }
        Map<Vector2i,Integer> map = level.canRotate() ? level.getBoostLevelMap(rotation) : level.getBoostLevelMap();
        LevelModulePreviewRenderer.render(event.getPoseStack(), stack, map, rotation, tooltipX, tooltipY, totalHeight, event.getScreenWidth(), event.getScreenHeight());
    }
}
