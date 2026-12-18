package com.c2h6s.etshtinker.client.render;

import com.c2h6s.etshtinker.util.Vector2i;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public class LevelModulePreviewRenderer extends GuiComponent {
    private static final ResourceLocation SLOT_TEXTURE = new ResourceLocation("etshtinker","textures/gui/single_slot.png");

    public static void render(PoseStack poseStack, ItemStack moduleStack, Map<Vector2i,Integer> map, int rotation, int tooltipX, int tooltipY, int tooltipHeight, int screenWidth, int screenHeight) {
        if (map == null || map.isEmpty()) return;
        int minX = 0, maxX = 0, minY = 0, maxY = 0;
        for (Vector2i v : map.keySet()) {
            if (v == null) continue;
            minX = Math.min(minX, v.x);
            maxX = Math.max(maxX, v.x);
            minY = Math.min(minY, v.y);
            maxY = Math.max(maxY, v.y);
        }
        int pad = 4;
        int bgW = (maxX - minX + 1) * 18 + pad * 2;
        int bgH = (maxY - minY + 1) * 18 + pad * 2;
        int pvX = tooltipX;
        if (pvX + bgW > screenWidth - 2) pvX = screenWidth - 2 - bgW;
        if (pvX < 2) pvX = 2;
        int pvY = tooltipY - bgH - 6;
        if (pvY < 2) pvY = tooltipY + tooltipHeight + 6;
        if (pvY + bgH > screenHeight - 2) pvY = screenHeight - 2 - bgH;
        PoseStack previewPose = new PoseStack();
        previewPose.translate(0, 0, 300);
        GuiComponent.fillGradient(previewPose, pvX - 3, pvY - 3, pvX + bgW + 3, pvY + bgH + 3, 0x505000FF, 0x5028007F,0);
        fill(previewPose, pvX - 3, pvY - 3, pvX + bgW + 3, pvY - 2, 0xF0100100);
        fill(previewPose, pvX - 3, pvY + bgH + 2, pvX + bgW + 3, pvY + bgH + 3, 0xF0100100);
        fill(previewPose, pvX - 3, pvY - 2, pvX - 2, pvY + bgH + 2, 0xF0100100);
        fill(previewPose, pvX + bgW + 2, pvY - 2, pvX + bgW + 3, pvY + bgH + 2, 0xF0100100);
        Minecraft minecraft = Minecraft.getInstance();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, SLOT_TEXTURE);
        for (Map.Entry<Vector2i,Integer> entry : map.entrySet()) {
            Vector2i v = entry.getKey();
            if (v == null || entry.getValue() == null || (v.x == 0 && v.y == 0)) continue;
            int cx = pvX + pad + (v.x - minX) * 18;
            int cy = pvY + pad + (v.y - minY) * 18;
            blit(previewPose, cx, cy, 0, 0, 18, 18, 18, 18);
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (Map.Entry<Vector2i,Integer> entry : map.entrySet()) {
            Vector2i v = entry.getKey();
            if (v == null || entry.getValue() == null || (v.x == 0 && v.y == 0) || entry.getValue() == 0) continue;
            int cx = pvX + pad + (v.x - minX) * 18;
            int cy = pvY + pad + (v.y - minY) * 18;
            String text = entry.getValue() > 0 ? "+" + entry.getValue() : String.valueOf(entry.getValue());
            int color = entry.getValue() > 0 ? 0x55FF55 : 0xFF5555;
            minecraft.font.drawShadow(previewPose, text, cx + 9 - minecraft.font.width(text) / 2, cy + 5, color);
        }
        int moduleX = pvX + pad + (0 - minX) * 18;
        int moduleY = pvY + pad + (0 - minY) * 18;
        float prevOffset = minecraft.getItemRenderer().blitOffset;
        minecraft.getItemRenderer().blitOffset = 300f;
        if (rotation != 0) {
            PoseStack modelView = RenderSystem.getModelViewStack();
            modelView.pushPose();
            modelView.translate(moduleX + 9, moduleY + 9, 0);
            modelView.mulPose(Vector3f.ZP.rotationDegrees(90f * rotation));
            RenderSystem.applyModelViewMatrix();
            minecraft.getItemRenderer().renderAndDecorateItem(moduleStack, -8, -8);
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
        } else {
            minecraft.getItemRenderer().renderAndDecorateItem(moduleStack, moduleX + 1, moduleY + 1);
        }
        minecraft.getItemRenderer().blitOffset = prevOffset;
    }
}
