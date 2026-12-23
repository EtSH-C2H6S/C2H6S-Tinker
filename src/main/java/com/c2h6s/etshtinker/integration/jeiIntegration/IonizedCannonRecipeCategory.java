package com.c2h6s.etshtinker.integration.jeiIntegration;

import com.c2h6s.etshtinker.etshtinker;
import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.recipes.IonizedCannonRecipe;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public class IonizedCannonRecipeCategory implements IRecipeCategory<IonizedCannonRecipe>{
    public static final ResourceLocation UID = new ResourceLocation(etshtinker.MOD_ID,
            "ionized_cannon");

    public static final ResourceLocation TEXTURE = new ResourceLocation(etshtinker.MOD_ID,
            "textures/gui/jei/gui_ionized_recipe.png");


    private final IDrawable background;

    private final IDrawable icon;


    public IonizedCannonRecipeCategory(IGuiHelper helper){
        this.background  = helper.createDrawable(TEXTURE,0,0,140,26);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,etshtinkerItems.IONIZED_CANNON.get().getRenderTool());

    }

    @Override
    public RecipeType<IonizedCannonRecipe> getRecipeType() {
        return JEIPlugin.IONIZED_CANNON;
    }


    @Override
    public Component getTitle() {
        return Component.translatable("etshtinker.jei.ionized_cannon");
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }


    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, IonizedCannonRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT,5,5).setFluidRenderer(1,false,16,16).addIngredient(ForgeTypes.FLUID_STACK,new FluidStack(recipe.getFluid(),1));
    }

    @Override
    public void draw(IonizedCannonRecipe recipe, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        Component damage =Component.translatable("etshtinker.tool.tooltip.effectivefluid").append(": ").withStyle(ChatFormatting.WHITE).append(Component.literal(String.format("%.2f",recipe.getDamage())).withStyle(style -> style.withColor(0xFFA1A3)));
        Component amount =Component.translatable("etshtinker.tool.tooltip.fluid_consumption").append(": ").withStyle(ChatFormatting.WHITE).append(Component.literal(IonizedCannon.BaseFluidConsumption(recipe.getFluid()) +" mB").withStyle(style -> style.withColor(0xFFA1A3)));
        if (recipe.getSpecial()!=null) {
            Component special = Component.translatable("etshtinker.tool.tooltip.fluidhasspecial").append(": ").withStyle(ChatFormatting.WHITE).append(recipe.getSpecial().getDisplayName());
            Minecraft.getInstance().font.draw(stack, special, 26, 17, 0);
        }
        Minecraft.getInstance().font.draw(stack, damage, 26, 1, 0);
        Minecraft.getInstance().font.draw(stack, amount, 26, 9, 0);
        IRecipeCategory.super.draw(recipe, recipeSlotsView, stack, mouseX, mouseY);
    }

    @Override
    public List<Component> getTooltipStrings(IonizedCannonRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (recipe.getSpecial()!=null&&mouseY>=17&&mouseY<=25&&mouseX>58){
            var tooltips = new ArrayList<>(List.of(recipe.getSpecial().getDisplayName()));
            tooltips.addAll(recipe.getSpecial().getTooltips());
            return tooltips;
        }
        return IRecipeCategory.super.getTooltipStrings(recipe, recipeSlotsView, mouseX, mouseY);
    }
}
