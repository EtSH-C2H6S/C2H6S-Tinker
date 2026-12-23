package com.c2h6s.etshtinker.tools.item.tinker;

import cofh.core.util.ProxyUtils;
import com.c2h6s.etshtinker.etshtinker;
import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.init.etshtinkerHook;
import com.c2h6s.etshtinker.init.etshtinkerToolStats;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonLevelModuleItem;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModuleItem;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleItem;
import com.c2h6s.etshtinker.menu.IonizedCannonModuleMenu;
import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.network.packet.FluidChamberSync;
import com.c2h6s.etshtinker.network.packet.IonizedCannonChargeSync;
import com.c2h6s.etshtinker.network.packet.IonizedCannonCooldownSync;
import com.c2h6s.etshtinker.network.packet.IonizedCannonModuleSync;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicMainModuleItem;
import com.c2h6s.etshtinker.util.Vector2i;
import com.hoshino.cti.Modifier.genre.elemental.radiance.InteractFinishHook;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.capability.ToolCapabilityProvider;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.TooltipBuilder;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nonnull;

import static com.c2h6s.etshtinker.Mapping.ionizerFluidMap.*;
import static com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule.TICKS_NOT_AUTO_FIRE;


import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper.TANK_HELPER;

public class IonizedCannon extends ModifiableItem {
    public IonizedCannon(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }
    @Override
    public List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
        tooltips = this.getIonizedCannonStats(tool, player, tooltips, key, tooltipFlag);
        return tooltips;
    }
    public static final ResourceLocation KEY_CURRENT_MODULE = etshtinker.getResourceLoc("current_module");
    public static final ResourceLocation KEY_AMMO = etshtinker.getResourceLoc("ammo");

    public static void findNextModule(ItemStack stack,@Nullable Player player){
        var tool = ToolStack.from(stack);
        var toolData = tool.getPersistentData();
        int currentIndex = toolData.getInt(KEY_CURRENT_MODULE);
        var inventoryOptional = getModuleInventory(stack);
        boolean newModuleFound = false;
        if (inventoryOptional.isPresent()) {
            var inventory = inventoryOptional.get();
            for (int i=0;i<27;i++){
                int index = currentIndex+i;
                index%=27;
                if (inventory.getSlot(index).moduleItem instanceof IIonizedCannonMainModuleItem){
                    toolData.putInt(KEY_CURRENT_MODULE,index);
                    newModuleFound = true;
                    break;
                }
            }
        }
        if (!newModuleFound&&player!=null){
            ProxyUtils.setOverlayMessage(player,Component.literal("无可用模块").withStyle(ChatFormatting.RED));
        }
    }
    public static IonizedCannonModuleSlot getOrFindModule(ItemStack stack,@Nullable Player player){
        var tool = ToolStack.from(stack);
        var toolData = tool.getPersistentData();
        var inventoryOptional = getModuleInventory(stack);
        if (inventoryOptional.isPresent()){
            var inventory = inventoryOptional.get();
            if (inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE)).isEmpty()||!(inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE)).moduleItem instanceof IIonizedCannonMainModuleItem))
                findNextModule(stack,player);
            return inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE));
        }
        return IonizedCannonModuleSlot.empty(toolData.getInt(KEY_CURRENT_MODULE));
    }
    public static IonizedCannonModuleSlot getModule(ItemStack stack,@Nullable Player player){
        var tool = ToolStack.from(stack);
        var toolData = tool.getPersistentData();
        var inventoryOptional = getModuleInventory(stack);
        if (inventoryOptional.isPresent()){
            var inventory = inventoryOptional.get();
            return inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE));
        }
        return IonizedCannonModuleSlot.empty(toolData.getInt(KEY_CURRENT_MODULE));
    }

    public static void findNextModule(IonizedCannonModuleInventory inventory,IToolStackView tool,@Nullable Player player) {
        var toolData = tool.getPersistentData();
        int currentIndex = toolData.getInt(KEY_CURRENT_MODULE);
        boolean newModuleFound = false;
        for (int i = 0; i < 27; i++) {
            int index = currentIndex + i;
            index %= 27;
            if (inventory.getSlot(index).moduleItem instanceof IIonizedCannonMainModuleItem) {
                toolData.putInt(KEY_CURRENT_MODULE, index);
                newModuleFound = true;
                break;
            }
        }
        if (!newModuleFound && player != null) {
            ProxyUtils.setOverlayMessage(player, Component.literal("无可用模块").withStyle(ChatFormatting.RED));
        }
    }
    public static IonizedCannonModuleSlot getOrFindModule(IonizedCannonModuleInventory inventory,IToolStackView tool,@Nullable Player player){
        var toolData = tool.getPersistentData();
        if (inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE)).isEmpty()||!(inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE)).moduleItem instanceof IIonizedCannonMainModuleItem))
                findNextModule(inventory,tool,player);
        return inventory.getSlot(toolData.getInt(KEY_CURRENT_MODULE));
    }
    public static Optional<IonizedCannonModuleSlot> findModule(IonizedCannonModuleInventory inventory, Predicate<Item> moduleFilter) {
        for (int i = 0; i < 27; i++) {
            var slot = inventory.getSlot(i);
            if (moduleFilter.test(slot.moduleItem)) {
                return Optional.of(slot);
            }
        }
        return Optional.empty();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        super.inventoryTick(stack,level,entity,slot,isSelected);
        if (isSelected&&entity instanceof ServerPlayer player){
            ToolStack tool = ToolStack.from(stack);
            packetHandler.sendToPlayer(new IonizedCannonModuleSync(tool.getPersistentData().getInt(KEY_CURRENT_MODULE)),player);
            FluidStack fluidStack  = TANK_HELPER.getFluid(tool);
            int vol = TANK_HELPER.getCapacity(tool);
            CompoundTag nbt = new CompoundTag();
            nbt.putInt("amount",fluidStack.getAmount());
            nbt.putInt("max",vol);
            packetHandler.sendToPlayer(new FluidChamberSync(nbt),player);
        }
    }


    public static int getConsumption(ToolStack tool, Player playerIn, FluidStack fluid, IonizedCannonModuleInventory inventory, IonizedCannonModuleSlot moduleSlot, IIonizedCannonMainModule module){
        int consumption = (int) Math.ceil(getFluidConsumption(tool, fluid) * module.getFluidMultiplier(tool, inventory, moduleSlot));
        int baseConsumption = consumption;
        for (var entry:tool.getModifierList()){
            consumption = entry.getHook(etshtinkerHook.FLUID_CONSUMPTION).getFluidConsumption(tool,fluid,playerIn,baseConsumption,consumption);
        }
        consumption = Math.max(1, consumption);
        return consumption;
    }
    public static void applyModuleCooldown(Player playerIn, ToolStack tool, BasicMainModuleItem moduleItem, IIonizedCannonMainModule module, IonizedCannonModuleInventory inventory, IonizedCannonModuleSlot moduleSlot){
        playerIn.getCooldowns().addCooldown(moduleItem, (int)Math.max(2,tool.getStats().getInt(etshtinkerToolStats.COOLDOWN)/module.getCooldownSpeed(tool,inventory,moduleSlot)));
    }
    public static void syncCooldown(Player player, Item item){
        if (player instanceof ServerPlayer serverPlayer) {
            var cooldownInstance = player.getCooldowns().cooldowns.get(item);
            if (cooldownInstance != null) {
                packetHandler.sendToPlayer(new IonizedCannonCooldownSync(ForgeRegistries.ITEMS.getKey(item), cooldownInstance.startTime, cooldownInstance.endTime), serverPlayer);
            }
        }
    }
    public static void reload(ToolStack tool,IIonizedCannonMainModule module,Player player,BasicMainModuleItem moduleItem,IonizedCannonModuleInventory inventory,IonizedCannonModuleSlot moduleSlot,int consumption){
        FluidStack fluid = TANK_HELPER.getFluid(tool);
        var toolData = tool.getPersistentData();
        int ammo = toolData.getInt(KEY_AMMO);
        int ammoToAdd = module.getMagazineSize(tool,inventory,moduleSlot);
        boolean enoughfluid = fluid.getAmount() >= consumption;
        if (ammo<=0){
            if (enoughfluid&&!wrongFluid(tool)){
                if (!player.isCreative())
                    TANK_HELPER.setFluid(tool,new FluidStack(fluid, fluid.getAmount() - consumption));
                toolData.putInt(KEY_AMMO,ammo+ammoToAdd);
                applyModuleCooldown(player,tool,moduleItem,module,inventory,moduleSlot);
            }
        }
    }

    /**
     * Right clicking this item inside the player inventory (with nothing on the cursor)
     * opens the module inventory GUI.
     */

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess carriedAccess) {
        if (action == ClickAction.SECONDARY && carried.isEmpty() && !(player.containerMenu instanceof IonizedCannonModuleMenu)) {
            if (player instanceof ServerPlayer serverPlayer) {
                int hostSlot = slot.getContainerSlot();
                NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                        (id, inventory, p) -> new IonizedCannonModuleMenu(id, inventory, hostSlot),
                        stack.getHoverName()), buf -> buf.writeVarInt(hostSlot));
            }
            return true;
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand hand) {
        ItemStack stack = playerIn.getItemInHand(hand);
        if (stack.getCount() > 1) {
            return InteractionResultHolder.pass(stack);
        }
        if (playerIn instanceof FakePlayer) {
            return InteractionResultHolder.fail(stack);
        }
        if (hand == InteractionHand.OFF_HAND) return InteractionResultHolder.fail(stack);
        ToolStack tool = ToolStack.from(stack);
        var toolData = tool.getPersistentData();
        if (tool.isBroken()) {
            return InteractionResultHolder.fail(stack);
        }
        var inventoryOptional = getModuleInventory(stack);
        if (inventoryOptional.isEmpty()) return InteractionResultHolder.fail(stack);
        var inventory = inventoryOptional.get();
        var moduleSlot = getOrFindModule(inventory, tool, playerIn);
        if (moduleSlot.isEmpty() || !(moduleSlot.moduleItem instanceof BasicMainModuleItem moduleItem))
            return InteractionResultHolder.fail(stack);
        var module = moduleItem.getMainModule();
        FluidStack fluid = TANK_HELPER.getFluid(tool);
        boolean needCharging = module.needCharging(tool,inventory,moduleSlot);
        boolean hasMagazine = module.hasMagazine(tool,inventory,moduleSlot);
        int consumption = getConsumption(tool,playerIn,fluid,inventory,moduleSlot,module);
        boolean iscreative = playerIn.isCreative();
        boolean enoughfluid = fluid.getAmount() >= consumption;

        if (hasMagazine&&!playerIn.getCooldowns().isOnCooldown(moduleItem)&&toolData.getInt(KEY_AMMO)<=0){
            reload(tool,module,playerIn,moduleItem,inventory,moduleSlot,consumption);
        }
        if (!needCharging){
            createPlasmaExplosion(tool,stack,worldIn,playerIn,0,moduleItem,module,inventory,moduleSlot,ShootTypes.SHOOT_WITHOUT_CHARGE,consumption);
            return InteractionResultHolder.pass(stack);
        }
        if (playerIn.getCooldowns().isOnCooldown(moduleItem))
            return InteractionResultHolder.pass(stack);


        if (!worldIn.isClientSide) {
            if (!iscreative && !enoughfluid) {
                return InteractionResultHolder.pass(stack);
            }
            if (!wrongFluid(tool)) {
                playerIn.startUsingItem(hand);
                return InteractionResultHolder.consume(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
    @Override
    public int getUseDuration(ItemStack stack) {
        ToolStack tool = ToolStack.from(stack);
        var toolData = tool.getPersistentData();
        var inventoryOptional = getModuleInventory(stack);
        if (inventoryOptional.isEmpty()) return TICKS_NOT_AUTO_FIRE;
        var inventory = inventoryOptional.get();
        var moduleSlot = getOrFindModule(inventory, tool, null);
        if (moduleSlot.isEmpty() || !(moduleSlot.moduleItem instanceof BasicMainModuleItem moduleItem))
            return TICKS_NOT_AUTO_FIRE;
        var module = moduleItem.getMainModule();
        if (!module.isAutoFire(tool,inventory,moduleSlot))
            return TICKS_NOT_AUTO_FIRE;

        return module.getTicksMaxCharge(tool,inventory,moduleSlot,null);
    }

    public static int getFluidBaseComsumption(FluidStack fluidStack){
        return BaseFluidConsumption(fluidStack.getFluid());
    }

    public static int BaseFluidConsumption(Fluid fluid){
        int amount =100;
        if (fluid!=null){
            if (fluid.builtInRegistryHolder().containsTag(TinkerTags.Fluids.SLIME_TOOLTIPS)){
                amount=50;
            }
            if (fluid.builtInRegistryHolder().containsTag(TinkerTags.Fluids.SMALL_GEM_TOOLTIPS)){
                amount=25;
            }
            if (fluid.builtInRegistryHolder().containsTag(TinkerTags.Fluids.LARGE_GEM_TOOLTIPS)){
                amount=25;
            }
            if (fluid.builtInRegistryHolder().containsTag(TinkerTags.Fluids.METAL_TOOLTIPS)){
                amount=20;
            }
        }
        return amount;
    }

    public static float getDamageMultiplier(ToolStack tool,@Nullable Player player){
        return (1 + tool.getStats().get(etshtinkerToolStats.DAMAGEMULTIPLIER)) * getToolAttackDamage(tool,player);
    }

    public static float getToolAttackDamage(ToolStack tool,@Nullable Player player){
        if (player!=null)
            return (float) (1+player.getAttributeValue(Attributes.ATTACK_DAMAGE)*0.35f);
        return 1+tool.getStats().get(ToolStats.ATTACK_DAMAGE)*0.35f;
    }

    public static int getFluidConsumption(ToolStack tool,FluidStack fluidStack){
        float consumption = (float) IonizedCannon.getFluidBaseComsumption(fluidStack) / tool.getStats().getInt(etshtinkerToolStats.FLUIDMULTIPLIER);
        consumption = Math.max(1, consumption);
        return (int) Math.ceil(consumption);
    }

    public void createPlasmaExplosion(ToolStack tool, ItemStack itemStack, Level level, Player player, int timeLeft, BasicMainModuleItem moduleItem, IIonizedCannonMainModule module, IonizedCannonModuleInventory inventory, IonizedCannonModuleSlot moduleSlot, ShootTypes type, int consumption) {
        FluidStack fluidStack = TANK_HELPER.getFluid(tool);
        Fluid fluid = fluidStack.getFluid();
        var toolData = tool.getPersistentData();
        boolean hasMagazine = module.hasMagazine(tool,inventory,moduleSlot);
        boolean canShoot = false;
        if (player.getCooldowns().isOnCooldown(moduleItem)) return;
        if (module.isCustomFireLogic(tool,level,player,inventory,moduleSlot)&&type!=ShootTypes.CUSTOM_LOGIC) return;
        if (type==ShootTypes.STOP_USING){
            int ticksRequired = module.getTicksMaxCharge(tool,inventory,moduleSlot,player);
            int totalTicks = itemStack.getUseDuration();
            if (totalTicks-timeLeft<ticksRequired) return;
        }
        if (hasMagazine){
            int ammo = toolData.getInt(KEY_AMMO);
            if (ammo>0){
                canShoot = true;
                toolData.putInt(KEY_AMMO,ammo-1);
            }
        }
        if (!canShoot && !hasMagazine && fluidStack.getAmount() >= consumption&&!wrongFluid(tool)) {
            applyModuleCooldown(player,tool,moduleItem,module,inventory,moduleSlot);
            if (!player.isCreative()) {
                TANK_HELPER.setFluid(tool, new FluidStack(fluidStack, fluidStack.getAmount() - consumption));
            }
            canShoot = true;
        }
        if (canShoot){
            InteractFinishHook.beforeFinishAll(tool,player);
            IonizedCannon.findModule(inventory,item -> item==etshtinkerItems.PARALLEL_COOLING_UNIVERSAL_MODULE.get()).ifPresent(moduleSlot1 -> {
                if (moduleSlot1.boostLevel>=0){
                    float percentage = Math.min(moduleSlot1.boostLevel*0.25f+0.25f,1);
                    List.copyOf(player.getCooldowns().cooldowns.keySet()).forEach(item -> {
                        if (item instanceof IIonizedCannonMainModuleItem&&item!=moduleItem) {
                            var cooldownInstance = player.getCooldowns().cooldowns.get(item);
                            if (cooldownInstance!=null) {
                                int toReduce = (int) ((cooldownInstance.endTime - cooldownInstance.startTime) * percentage);
                                player.getCooldowns().cooldowns.put(item, new ItemCooldowns.CooldownInstance(cooldownInstance.startTime - toReduce, cooldownInstance.endTime - toReduce));
                                syncCooldown(player,item);
                            }
                        }
                    });
                }
            });
            var projectile = module.getEntity(tool,level,player,inventory,moduleSlot);
            float damage = getDamageMultiplier(tool,player)*module.getDamageMultiplier(tool,inventory,moduleSlot);
            if (projectile != null) {
                projectile.shootByPlayer(tool,level,player,inventory,moduleSlot,type,fluidStack,damage,
                        tool.getStats().get(etshtinkerToolStats.PLASMARANGE)*module.getLength(tool,inventory,moduleSlot),
                        tool.getStats().get(etshtinkerToolStats.SCATTER),
                        tool.getStats().get(etshtinkerToolStats.SCALE));
                level.addFreshEntity(projectile);
            }
            InteractFinishHook.afterFinishAll(tool,player);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (living instanceof ServerPlayer player){
            packetHandler.sendToPlayer(new IonizedCannonChargeSync(0),player);
        }
        if (living instanceof Player player){
            var tool = ToolStack.from(stack);
            getModuleInventory(stack).ifPresent(inventory -> {
                var slot = IonizedCannon.getOrFindModule(inventory,tool,player);
                var moduleItem =(BasicMainModuleItem) slot.moduleItem;
                var module = moduleItem.getMainModule();
                var consumption = getConsumption(tool,player,TANK_HELPER.getFluid(tool),inventory,slot,module);
                if (module.needCharging(tool,inventory,slot))
                    createPlasmaExplosion(tool,stack,player.level,player,timeLeft,moduleItem,module,inventory,slot,ShootTypes.STOP_USING,consumption);
            });
        }
    }
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (living instanceof ServerPlayer player){
            packetHandler.sendToPlayer(new IonizedCannonChargeSync(0),player);
        }
        if (living instanceof Player player){
            var tool = ToolStack.from(stack);
            getModuleInventory(stack).ifPresent(inventory -> {
                var slot = IonizedCannon.getOrFindModule(inventory,tool,player);
                var moduleItem =(BasicMainModuleItem) slot.moduleItem;
                var module = moduleItem.getMainModule();
                var consumption = getConsumption(tool,player,TANK_HELPER.getFluid(tool),inventory,slot,module);
                if (module.isAutoFire(tool,inventory,slot)&&module.needCharging(tool,inventory,slot))
                    createPlasmaExplosion(tool,stack,player.level,player,0,moduleItem,module,inventory,slot,ShootTypes.STOP_USING,consumption);
            });
        }
        return stack;
    }
    public static boolean wrongFluid(IToolStackView tool){
        Fluid fluid =TANK_HELPER.getFluid(tool).getFluid();
        return getFluidparticle(fluid) == null;
    }
    public boolean noFluid(IToolStackView tool){
        FluidStack fluid =TANK_HELPER.getFluid(tool);
        return fluid.getAmount()<=0;
    }
    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int chargeRemaining) {
        ToolStack tool = ToolStack.from(stack);
        if (living instanceof Player player) {
            getModuleInventory(stack).ifPresent(inventory -> {
                var slot = IonizedCannon.getOrFindModule(inventory, tool, player);
                var moduleItem = (BasicMainModuleItem) slot.moduleItem;
                var module = moduleItem.getMainModule();
                if (living instanceof ServerPlayer serverPlayer) {
                    float perc = Mth.clamp((float) (this.getUseDuration(stack) - chargeRemaining) /module.getTicksMaxCharge(tool,inventory,slot,player), 0, 1);
                    packetHandler.sendToPlayer(new IonizedCannonChargeSync(perc), serverPlayer);
                }
                InteractFinishHook.onUsingTickAll(tool,living);
                module.onUseTick(player.level,player,tool,chargeRemaining,inventory,slot);
            });
        }
    }

    public List<Component> getIonizedCannonStats(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
        TooltipBuilder builder = new TooltipBuilder(tool, tooltips);
        if (tool.hasTag(TinkerTags.Items.DURABILITY)) {
            builder.add(ToolStats.DURABILITY);
        }
        if (tool.hasTag(TinkerTags.Items.MELEE)) {
            builder.add(ToolStats.ATTACK_DAMAGE);
            builder.add(ToolStats.ATTACK_SPEED);
        }
        builder.add(Component.translatable("etshtinker.tool.tooltip.plasmarange").append(":"+String.format("%.01f",tool.getStats().get(etshtinkerToolStats.PLASMARANGE))));
        builder.add(Component.translatable("etshtinker.tool.tooltip.damagemultiplier").append(":"+String.format("%.01f",getDamageMultiplier((ToolStack) tool,player))));
        builder.add(Component.translatable("etshtinker.tool.tooltip.chargespeed").append(":"+String.valueOf((int) (40/tool.getStats().get(ToolStats.ATTACK_SPEED)))));
        builder.add(Component.translatable("etshtinker.tool.tooltip.cooldown").append(":"+String.valueOf(tool.getStats().get(etshtinkerToolStats.COOLDOWN))).withStyle(ChatFormatting.GOLD));
        builder.add(Component.translatable("etshtinker.tool.tooltip.scatter").append(":"+String.format("%.01f",tool.getStats().get(etshtinkerToolStats.SCATTER))).withStyle(ChatFormatting.GOLD));
        builder.addAllFreeSlots();
        if (!wrongFluid(tool)){
            builder.add(Component.translatable("etshtinker.tool.tooltip.powerfactor").append(":" + getFluidConsumption((ToolStack) tool, TANK_HELPER.getFluid(tool)) ).append(" mB").withStyle(ChatFormatting.GOLD));
            builder.add(Component.translatable("etshtinker.tool.tooltip.effectivefluid").append(":"+String.format("%.001f",getFluidDamage(TANK_HELPER.getFluid(tool).getFluid()))).withStyle(ChatFormatting.GREEN));
            builder.add(Component.translatable("etshtinker.tool.tooltip.fluid_consumption").append(":"+String.valueOf(getFluidBaseComsumption(TANK_HELPER.getFluid(tool)))).append(" mB").withStyle(ChatFormatting.YELLOW));
            if (getFluidSpecial(TANK_HELPER.getFluid(tool).getFluid())!=null){
                builder.add(Component.translatable("etshtinker.tool.tooltip.fluidhasspecial").append(":").append(Component.translatable("etshtinker.tool.tooltip.fluidspecial."+getFluidSpecial(TANK_HELPER.getFluid(tool).getFluid()))).withStyle(ChatFormatting.AQUA));
            }
        } else{
            if (noFluid(tool)){
                builder.add(Component.translatable("etshtinker.tool.tooltip.nofluid").withStyle(ChatFormatting.RED));
            }
            else {
                builder.add(Component.translatable("etshtinker.tool.tooltip.wrongfluid").withStyle(ChatFormatting.RED));
            }
        }
        Iterator var7 = tool.getModifierList().iterator();

        while(var7.hasNext()) {
            ModifierEntry entry = (ModifierEntry)var7.next();
            entry.getHook(ModifierHooks.TOOLTIP).addTooltip(tool, entry, player, tooltips, key, tooltipFlag);
        }

        return tooltips;
    }

    public static class IonizedCannonModuleInventory implements IItemHandler {
        public final IToolStackView parentTool;
        public static final ResourceLocation KEY_INVENTORY = etshtinker.getResourceLoc("modules");
        public static final String KEY_ITEM = "i";
        public static final String KEY_BOOST_LEVEL = "l";
        public static final String KEY_ROTATION = "r";
        private final CompoundTag inventoryNBT;
        private IonizedCannonModuleSlot[] slotCache = null;

        public IonizedCannonModuleInventory(Supplier<IToolStackView> parentTool) {
            this.parentTool = parentTool.get();
            if (this.parentTool.getPersistentData().contains(KEY_INVENTORY, Tag.TAG_COMPOUND))
                this.inventoryNBT = this.parentTool.getPersistentData().getCompound(KEY_INVENTORY);
            else {
                var nbt = new CompoundTag();
                var slotNbt = new CompoundTag();
                slotNbt.putString(KEY_ITEM, etshtinkerItems.SONIC_BOOM_MODULE.getId().toString());
                slotNbt.putInt(KEY_BOOST_LEVEL,0);
                nbt.put(String.valueOf(0),slotNbt);
                this.inventoryNBT = nbt;
            }
        }

        public void saveToTool(){
            parentTool.getPersistentData().put(KEY_INVENTORY,inventoryNBT);
        }

        private IonizedCannonModuleSlot[] getSlotCache(){
            if (slotCache == null) {
                IonizedCannonModuleSlot[] cache = new IonizedCannonModuleSlot[getSlots()];
                for (int i = 0; i < cache.length; i++) {
                    if (inventoryNBT.contains(String.valueOf(i),Tag.TAG_COMPOUND)) {
                        var slotNbt = inventoryNBT.getCompound(String.valueOf(i));
                        int rotation = slotNbt.contains(KEY_ROTATION,Tag.TAG_INT)?slotNbt.getInt(KEY_ROTATION):0;
                        cache[i] = new IonizedCannonModuleSlot(i, ForgeRegistries.ITEMS.getValue(new ResourceLocation(slotNbt.getString(KEY_ITEM))),slotNbt.getInt(KEY_BOOST_LEVEL),rotation);
                    } else {
                        cache[i] = IonizedCannonModuleSlot.empty(i);
                    }
                }
                slotCache = cache;
            }
            return slotCache;
        }

        public IonizedCannonModuleSlot getSlot(int index){
            if (index < 0 || index >= getSlots()) return IonizedCannonModuleSlot.empty(index);
            return getSlotCache()[index];
        }
        public IonizedCannonModuleSlot getSlotAt(int x,int y){
            return getSlot(9*y+x);
        }
        public IonizedCannonModuleSlot getSlotAt(Vector2i vector2i){
            return getSlotAt(vector2i.x,vector2i.y);
        }
        public Collection<IonizedCannonModuleSlot> getActiveSlotsRelativeTo(IonizedCannonModuleSlot moduleSlot){
            Vector2i slotPos = new Vector2i(moduleSlot.index%9,moduleSlot.index/9);
            List<IonizedCannonModuleSlot> slots = new ArrayList<>();
            List.of(new Vector2i(1,0),new Vector2i(0,1),new Vector2i(-1,0),new Vector2i(0,-1)).forEach(vector2i -> {
                var newPos = slotPos.add(vector2i);
                if (!getSlotAt(newPos).isEmpty()) slots.add(getSlotAt(newPos));
            });
            return slots;
        }


        public void setSlot(int index,IonizedCannonModuleSlot slot){
            IonizedCannonModuleSlot old = getSlot(index);
            if (!old.isEmpty() && old.moduleItem instanceof IIonizedCannonLevelModuleItem oldLevel) {
                if (oldLevel.canRotate())
                    applyLevelBoost(oldLevel.getBoostLevelMap(old.rotation),index,-1);
                else applyLevelBoost(oldLevel.getBoostLevelMap(),index,-1);
            }
            rawSetSlot(index,slot);
            if (!slot.isEmpty() && slot.moduleItem instanceof IIonizedCannonLevelModuleItem newLevel) {
                if (newLevel.canRotate())
                    applyLevelBoost(newLevel.getBoostLevelMap(slot.rotation),index,1);
                else applyLevelBoost(newLevel.getBoostLevelMap(),index,1);
            }
            saveToTool();
        }

        public void rotateSlot(int index){
            IonizedCannonModuleSlot slot = getSlot(index);
            if (slot.isEmpty() || !(slot.moduleItem instanceof IIonizedCannonLevelModuleItem level) || !level.canRotate()) return;
            applyLevelBoost(level.getBoostLevelMap(slot.rotation),index,-1);
            int newRotation = (slot.rotation+1)%4;
            rawSetSlot(index,new IonizedCannonModuleSlot(index,slot.moduleItem,slot.boostLevel,newRotation));
            applyLevelBoost(level.getBoostLevelMap(newRotation),index,1);
            saveToTool();
        }

        private void rawSetSlot(int index,IonizedCannonModuleSlot slot){
            CompoundTag slotNBT = new CompoundTag();
            slotNBT.putString(KEY_ITEM,ForgeRegistries.ITEMS.getKey(slot.moduleItem).toString());
            slotNBT.putInt(KEY_BOOST_LEVEL,slot.boostLevel);
            if (slot.rotation!=0)
                slotNBT.putInt(KEY_ROTATION,slot.rotation);
            inventoryNBT.put(String.valueOf(index),slotNBT);
            if (slotCache != null) slotCache[index] = slot;
        }

        private void applyLevelBoost(Map<Vector2i,Integer> map,int index,int direction){
            if (map == null) return;
            int x = index % 9;
            int y = index / 9;
            for (Map.Entry<Vector2i,Integer> entry : map.entrySet()){
                if (entry.getKey() == null || entry.getValue() == null) continue;
                int tx = x + entry.getKey().x;
                int ty = y + entry.getKey().y;
                if (tx < 0 || tx > 8 || ty < 0 || ty > 2) continue;
                int targetIndex = 9*ty+tx;
                if (targetIndex == index) continue;
                IonizedCannonModuleSlot target = getSlot(targetIndex);
                rawSetSlot(targetIndex,new IonizedCannonModuleSlot(targetIndex,target.moduleItem,target.boostLevel + direction*entry.getValue(),target.rotation));
            }
        }

        @Override
        public int getSlots() {
            return 27;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            if (slot>=27) return ItemStack.EMPTY;
            return new ItemStack(getSlot(slot).moduleItem);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (!isItemValid(slot,stack)) return stack;
            if (!simulate) {
                var moduleSlot = getSlot(slot);
                this.setSlot(slot,new IonizedCannonModuleSlot(slot,stack.getItem(),moduleSlot.boostLevel));
            }
            return stack.getCount()>1?new ItemStack(stack.getItem(),stack.getCount()-1):ItemStack.EMPTY;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot>=27) return ItemStack.EMPTY;
            var moduleSlot = getSlot(slot);
            if (moduleSlot.isEmpty()) return ItemStack.EMPTY;
            if (!simulate) {
                setSlot(slot,new IonizedCannonModuleSlot(slot,Items.AIR,moduleSlot.boostLevel));
            }
            return new ItemStack(moduleSlot.moduleItem);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (stack.isEmpty()||!(stack.getItem() instanceof IIonizedCannonModuleItem moduleItem)) return false;
            if (moduleItem.getModule().isUnique()&&hasItem(stack.getItem())) return false;
            return slot<27&&getSlot(slot).moduleItem==Items.AIR;
        }

        public boolean hasItem(Item item){
            return Arrays.stream(getSlotCache()).anyMatch(moduleSlot -> moduleSlot.moduleItem==item);
        }
    }
    public static class IonizedCannonModuleSlot {
        public final int index;
        public final @Nonnull Item moduleItem;
        public final int boostLevel;
        public final int rotation;
        public static IonizedCannonModuleSlot empty(int index){
            return new IonizedCannonModuleSlot(index, Items.AIR,0,0);
        }

        public boolean isEmpty(){
            return moduleItem==Items.AIR;
        }

        public IonizedCannonModuleSlot(int index, Item moduleItem, int boostLevel,int rotation) {
            this.index = index;
            this.moduleItem = moduleItem!=null?moduleItem:Items.AIR;
            this.boostLevel = boostLevel;
            this.rotation = rotation;
        }
        public IonizedCannonModuleSlot(int index, Item moduleItem, int boostLevel) {
            this(index,moduleItem,boostLevel,0);
        }
    }

    public static Optional<IonizedCannonModuleInventory> getModuleInventory(ItemStack stack){
        var handler = stack.getCapability(ForgeCapabilities.ITEM_HANDLER,null).orElse(null);
        if (handler instanceof IonizedCannonModuleInventory inventory) return Optional.of(inventory);
        return Optional.empty();
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ToolCapabilityProvider(stack){
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                if (cap== ForgeCapabilities.ITEM_HANDLER)
                    return LazyOptional.of(()->new IonizedCannonModuleInventory(()->ToolStack.from(stack))).cast();
                return super.getCapability(cap, side);
            }
        };
    }

    public enum ShootTypes {
        ON_USING,
        SHOOT_WITHOUT_CHARGE,
        FINISH_USING,
        STOP_USING,
        CUSTOM_LOGIC
    }
}
