package com.c2h6s.etshtinker.client.screen;

import com.c2h6s.etshtinker.interfaces.IIonizedCannonLevelModuleItem;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleDisplay;
import com.c2h6s.etshtinker.menu.IonizedCannonModuleMenu;
import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.network.packet.RotateIonizedCannonModulePacket;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon.IonizedCannonModuleInventory;
import com.c2h6s.etshtinker.util.Vector2i;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class IonizedCannonModuleScreen extends AbstractContainerScreen<IonizedCannonModuleMenu> {
    /** vanilla large chest texture, the 3 rows (27 slots) variant sits at the top of this texture */
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final ResourceLocation SLOT_TEXTURE = new ResourceLocation("etshtinker","textures/gui/single_slot.png");
    private static final int CONTAINER_ROWS = 3;

    public IonizedCannonModuleScreen(IonizedCannonModuleMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageHeight = 114 + CONTAINER_ROWS * 18;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTicks);
        this.renderRotatedModuleItems(poseStack);
        this.renderModuleBoostLevels(poseStack);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    private void renderRotatedModuleItems(PoseStack poseStack) {
        Optional<IonizedCannonModuleInventory> inventoryOptional = IonizedCannon.getModuleInventory(this.menu.getHostStack());
        if (inventoryOptional.isEmpty()) {
            return;
        }
        IonizedCannonModuleInventory inventory = inventoryOptional.get();
        Minecraft minecraft = Minecraft.getInstance();
        for (int i = 0; i < IonizedCannonModuleMenu.MODULE_SLOTS; i++) {
            IonizedCannon.IonizedCannonModuleSlot moduleSlot = inventory.getSlot(i);
            if (moduleSlot.isEmpty() || !(moduleSlot.moduleItem instanceof IIonizedCannonLevelModuleItem level) || !level.canRotate() || moduleSlot.rotation == 0) {
                continue;
            }
            Slot menuSlot = this.menu.getSlot(i);
            ItemStack stack = new ItemStack(moduleSlot.moduleItem);
            int x = this.leftPos + menuSlot.x;
            int y = this.topPos + menuSlot.y;
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, TEXTURE);
            RenderSystem.disableDepthTest();
            this.blit(poseStack, x - 1, y - 1, menuSlot.x - 1, menuSlot.y - 1, 18, 18);
            RenderSystem.enableDepthTest();
            PoseStack modelView = RenderSystem.getModelViewStack();
            modelView.pushPose();
            modelView.translate(x + 8, y + 8, 0);
            modelView.mulPose(Vector3f.ZP.rotationDegrees(90f * moduleSlot.rotation));
            RenderSystem.applyModelViewMatrix();
            minecraft.getItemRenderer().blitOffset = 100f;
            minecraft.getItemRenderer().renderAndDecorateItem(stack, -8, -8);
            minecraft.getItemRenderer().blitOffset = 0f;
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
            if (this.hoveredSlot == menuSlot) {
                RenderSystem.disableDepthTest();
                renderSlotHighlight(poseStack, x, y, 100);
                RenderSystem.enableDepthTest();
            }
        }
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTicks, int x, int y) {
        RenderSystem.setShaderTexture(0, TEXTURE);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.blit(poseStack, i, j, 0, 0, this.imageWidth, CONTAINER_ROWS * 18 + 17);
        this.blit(poseStack, i, j + CONTAINER_ROWS * 18 + 17, 0, 126, this.imageWidth, 96);
    }

    /**
     * Draws the boost level of each module slot with the exact same style
     * and position vanilla uses for item count rendering.
     * Drawn whenever the slot holds an item, or the boost level is nonzero.
     */
    private void renderModuleBoostLevels(PoseStack poseStack) {
        Optional<IonizedCannonModuleInventory> inventoryOptional = IonizedCannon.getModuleInventory(this.menu.getHostStack());
        if (inventoryOptional.isEmpty()) {
            return;
        }
        IonizedCannonModuleInventory inventory = inventoryOptional.get();
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        for (int i = 0; i < IonizedCannonModuleMenu.MODULE_SLOTS; i++) {
            Slot slot = this.menu.getSlot(i);
            int boost = inventory.getSlot(i).boostLevel;
            if (!slot.hasItem() && boost == 0) {
                continue;
            }
            String s = String.valueOf(boost);
            int x = this.leftPos + slot.x;
            int y = this.topPos + slot.y;
            PoseStack innerPose = new PoseStack();
            innerPose.translate(0.0D, 0.0D, 300.0F);
            this.font.drawInBatch(s, (float) (x + 19 - 2 - this.font.width(s)), (float) (y + 6 + 3),
                    0xFFFFFF, true, innerPose.last().pose(), bufferSource, false, 0, 15728880);
        }
        bufferSource.endBatch();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && this.hoveredSlot instanceof IonizedCannonModuleMenu.ModuleSlot moduleSlot) {
            ItemStack stack = moduleSlot.getItem();
            if (stack.getItem() instanceof IIonizedCannonLevelModuleItem level && level.canRotate()) {
                packetHandler.sendToServer(new RotateIonizedCannonModulePacket(moduleSlot.getSlotIndex()));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderTooltip(PoseStack poseStack, ItemStack stack, int x, int y) {
        if (stack.getItem() instanceof IIonizedCannonLevelModuleItem level) {
            List<Component> tooltips = new ArrayList<>();
            int rotation = 0;
            Optional<IonizedCannonModuleInventory> inventoryOptional = IonizedCannon.getModuleInventory(this.menu.getHostStack());
            if (this.hoveredSlot instanceof IonizedCannonModuleMenu.ModuleSlot moduleSlot) {
                tooltips.add(stack.getDisplayName());
                IonizedCannon.IonizedCannonModuleSlot slot = inventoryOptional
                        .map(inventory -> inventory.getSlot(moduleSlot.getSlotIndex()))
                        .orElseGet(() -> IonizedCannon.IonizedCannonModuleSlot.empty(moduleSlot.getSlotIndex()));
                rotation = slot.rotation;
                if (stack.getItem() instanceof IIonizedCannonModuleDisplay display) {
                    inventoryOptional.ifPresent(inventory -> display.addTooltipsWithModuleInventory(
                            stack, SafeClientAccess.getLevel(), tooltips, TooltipFlag.Default.NORMAL,
                            (ToolStack) inventory.parentTool, slot.boostLevel, inventory, slot));
                }
            } else {
                tooltips.addAll(this.getTooltipFromItem(stack));
            }
            int maxWidth = 0;
            for (Component component : tooltips) {
                maxWidth = Math.max(maxWidth, this.font.width(component));
            }
            int totalHeight = tooltips.size() > 1 ? tooltips.size() * 9 : 7;
            int tooltipX = x + 12;
            if (tooltipX + maxWidth > this.width) {
                tooltipX -= 28 + maxWidth;
            }
            int tooltipY = y - 12;
            if (tooltipY + totalHeight + 6 > this.height) {
                tooltipY = this.height - totalHeight - 6;
            }
            Map<Vector2i,Integer> map = level.canRotate() ? level.getBoostLevelMap(rotation) : level.getBoostLevelMap();
            this.renderLevelModulePreview(poseStack, stack, map, rotation, tooltipX, tooltipY, totalHeight);
            this.renderComponentTooltip(poseStack, tooltips, x, y, null, stack);
            return;
        }
        if (this.hoveredSlot instanceof IonizedCannonModuleMenu.ModuleSlot moduleSlot
                && stack.getItem() instanceof IIonizedCannonModuleDisplay display) {
            Optional<IonizedCannonModuleInventory> inventoryOptional = IonizedCannon.getModuleInventory(this.menu.getHostStack());
            List<Component> tooltips = new ArrayList<>();
                tooltips.add(stack.getDisplayName());
            inventoryOptional.ifPresent(inventory -> {
                var slot = inventory.getSlot(moduleSlot.getSlotIndex());
                int boost = slot.boostLevel;
                ToolStack tool = (ToolStack) inventory.parentTool;
                TooltipFlag flag = TooltipFlag.Default.NORMAL;
                display.addTooltipsWithModuleInventory(stack, SafeClientAccess.getLevel(),tooltips,flag,tool,boost,inventory,slot);
            });

            this.renderComponentTooltip(poseStack, tooltips, x, y, null, stack);
            return;
        }
        super.renderTooltip(poseStack, stack, x, y);
    }

    private void renderLevelModulePreview(PoseStack poseStack, ItemStack moduleStack, Map<Vector2i,Integer> map, int rotation, int tooltipX, int tooltipY, int tooltipHeight) {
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
        if (pvX + bgW > this.width - 2) pvX = this.width - 2 - bgW;
        if (pvX < 2) pvX = 2;
        int pvY = tooltipY - bgH - 6;
        if (pvY < 2) pvY = tooltipY + tooltipHeight + 6;
        if (pvY + bgH > this.height - 2) pvY = this.height - 2 - bgH;
        PoseStack previewPose = new PoseStack();
        previewPose.translate(0, 0, 300);
        this.fillGradient(previewPose, pvX - 3, pvY - 3, pvX + bgW + 3, pvY + bgH + 3, 0x505000FF, 0x5028007F);
        this.fill(previewPose, pvX - 3, pvY - 3, pvX + bgW + 3, pvY - 2, 0xF0100100);
        this.fill(previewPose, pvX - 3, pvY + bgH + 2, pvX + bgW + 3, pvY + bgH + 3, 0xF0100100);
        this.fill(previewPose, pvX - 3, pvY - 2, pvX - 2, pvY + bgH + 2, 0xF0100100);
        this.fill(previewPose, pvX + bgW + 2, pvY - 2, pvX + bgW + 3, pvY + bgH + 2, 0xF0100100);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, SLOT_TEXTURE);
        for (Map.Entry<Vector2i,Integer> entry : map.entrySet()) {
            Vector2i v = entry.getKey();
            if (v == null || entry.getValue() == null || (v.x == 0 && v.y == 0)) continue;
            int cx = pvX + pad + (v.x - minX) * 18;
            int cy = pvY + pad + (v.y - minY) * 18;
            this.blit(previewPose, cx, cy, 0, 0, 18, 18, 18, 18);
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
            this.font.drawShadow(previewPose, text, cx + 9 - this.font.width(text) / 2, cy + 5, color);
        }
        Minecraft minecraft = Minecraft.getInstance();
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
