package com.c2h6s.etshtinker.interfaces;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.google.common.util.concurrent.AtomicDouble;
import com.hoshino.cti.Modifier.genre.elemental.ElementalRelease;
import com.hoshino.cti.content.materialGenre.GenreManager;
import com.hoshino.cti.register.CtiAttributes;
import com.hoshino.cti.register.CtiEffects;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.concurrent.atomic.AtomicInteger;

public interface IIonizedCannonMainModule extends IIonizedCannonModule{
    int TICKS_NOT_AUTO_FIRE = 72000;
    @Override
    default boolean isUnique(){
        return true;
    }
    default boolean isAutoFire(IToolStackView tool,IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot){
        float f = isAutoFire()?1f:0f;
        return calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_AUTOFIRE,f,f)>=1f;
    }
    boolean isAutoFire();

    default boolean needCharging(IToolStackView tool,IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot){
        float f = needCharging()?1f:0f;
        return calculateBoostModules(tool,inventory,slot,"needCharging",f,f)>=1f;
    }
    boolean needCharging();

    default boolean hasMagazine(IToolStackView tool,IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot){
        float f  = hasMagazine()?1f:0f;
        return calculateBoostModules(tool,inventory,slot,"hasMagazine",f,f)>=1f;
    }
    boolean hasMagazine();

    default float getFluidMultiplier(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot){
        return calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_FLUID,getFluidMultiplier(0),getFluidMultiplier(slot.boostLevel));
    }
    float getFluidMultiplier(int boostLevel);

    default float getDamageMultiplier(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot){
        return calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_DAMAGE,getDamageMultiplier(0),getDamageMultiplier(slot.boostLevel));
    }
    float getDamageMultiplier(int boostLevel);
    default float getCooldownSpeed(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot){
        return calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_COOLDOWN,getCooldownSpeed(0),getCooldownSpeed(slot.boostLevel));
    }
    float getCooldownSpeed(int boostLevel);
    default float getChargeSpeed(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot){
        return calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_CHARGE,getChargeSpeed(0),getChargeSpeed(slot.boostLevel));
    }
    float getChargeSpeed(int boostLevel);
    default float getLength(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot){
        return calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_LENGTH,getLength(0),getLength(slot.boostLevel));
    }
    float getLength(int boostLevel);
    default int getMagazineSize(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot){
        return Math.round(calculateBoostModules(tool,inventory,slot,IIonizedCannonBoostModule.KEY_AMMO,getMagazineSize(0),getMagazineSize(slot.boostLevel)));
    }
    int getMagazineSize(int boostLevel);

    static float getPlayerAttackDelay(Player player,float attackSpeedMultiplier) {
        float delay = player.getCurrentItemAttackStrengthDelay()/attackSpeedMultiplier;
        ItemStack itemStack = player.getMainHandItem();
        if (itemStack.getItem() instanceof IModifiable) {
            ToolStack tool = ToolStack.from(itemStack);
            if (player.hasEffect(CtiEffects.OVERHEAT.get()) && tool.getModifierLevel(CtiModifiers.THERMAL_THRUST.getId()) > 0) {
                AtomicInteger elementalReleaseLv = new AtomicInteger(0);
                player.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((cap) -> elementalReleaseLv.set((Integer)cap.get(ElementalRelease.KEY_ELEMENTAL_RELEASE, 0)));
                return (20.0F/attackSpeedMultiplier) / GenreManager.calculateElementalRelease(elementalReleaseLv.get(), (float)player.getAttributeValue(Attributes.ATTACK_SPEED), (float)(player.getAttributeValue((Attribute) CtiAttributes.BURNT_ATTACK_SPEED.get()) * (double)0.8F + player.getAttributeValue(Attributes.ATTACK_SPEED) * (double)0.2F));
            }
        }
        return delay < 10.0F ? delay * 0.7F + 3.0F : delay;
    }
    default float calculateBoostModules(IToolStackView tool,IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot,String key,float value,float baseValue){
        AtomicDouble atomicDouble = new AtomicDouble(value);
        inventory.getActiveSlotsRelativeTo(slot).forEach(slot1->{
            if (slot1.moduleItem instanceof IIonizedCannonModuleItem moduleItem&&moduleItem.getModule() instanceof IIonizedCannonBoostModule boostModule&&boostModule.isCompactableTo(tool,this,slot,inventory)){
                atomicDouble.set(boostModule.getBoost(tool,inventory,slot1,key,baseValue,atomicDouble.floatValue()));
            }
        });
        return atomicDouble.floatValue();
    }
    default int getTicksMaxCharge(IToolStackView tool,IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot,@Nullable Player player){
        float speed = getChargeSpeed(tool,inventory,slot);
        float ticks = (20f/speed) / tool.getStats().get(ToolStats.ATTACK_SPEED);
        if (ticks<10) ticks = 3f+ticks*0.7f;
        if (player!=null)
            ticks = Math.min(ticks,getPlayerAttackDelay(player,speed));
        return Math.round(ticks);
    }
    void onUseTick(Level level, Player player, IToolStackView tool, int chargeRemaining,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    void onFinishUsing(IToolStackView tool, Level level, Player player,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    void onReleaseUsing(ItemStack stack, Level level, Player player, int timeLeft,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    @Nullable IonizedCannonProjectileEntity getEntity(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    default boolean isCustomFireLogic(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot){
        return getEntity(tool,level,player,inventory,slot)==null;
    }
}
