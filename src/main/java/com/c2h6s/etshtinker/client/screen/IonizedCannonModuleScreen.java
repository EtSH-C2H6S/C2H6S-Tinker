package com.c2h6s.etshtinker.client.screen;

import com.c2h6s.etshtinker.interfaces.IIonizedCannonLevelModuleItem;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleDisplay;
import com.c2h6s.etshtinker.menu.IonizedCannonModuleMenu;
import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.network.packet.RotateIonizedCannonModulePacket;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon.IonizedCannonModuleInventory;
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
import java.util.Optional;

public class IonizedCannonModuleScreen extends AbstractContainerScreen<IonizedCannonModuleMenu> {
    /** vanilla large chest texture, the 3 rows (27 slots) variant sits at the top of this texture */
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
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
            int color = boost<0?0xFF0000:(boost==0?0xFFFFFF:0x00FF00);
            this.font.drawInBatch(s, (float) (x + 19 - 2 - this.font.width(s)), (float) (y + 6 + 3),
                    color, true, innerPose.last().pose(), bufferSource, false, 0, 15728880);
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

    public int getHoveredModuleRotation(ItemStack stack) {
        if (this.hoveredSlot instanceof IonizedCannonModuleMenu.ModuleSlot moduleSlot
                && moduleSlot.getItem().getItem() == stack.getItem()
                && stack.getItem() instanceof IIonizedCannonLevelModuleItem level && level.canRotate()) {
            return IonizedCannon.getModuleInventory(this.menu.getHostStack())
                    .map(inventory -> inventory.getSlot(moduleSlot.getSlotIndex()).rotation)
                    .orElse(0);
        }
        return 0;
    }
}
