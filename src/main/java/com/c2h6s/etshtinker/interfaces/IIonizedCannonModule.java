package com.c2h6s.etshtinker.interfaces;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.hoshino.cti.Modifier.genre.elemental.ElementalRelease;
import com.hoshino.cti.content.materialGenre.GenreManager;
import com.hoshino.cti.register.CtiAttributes;
import com.hoshino.cti.register.CtiEffects;
import com.hoshino.cti.register.CtiModifiers;
import com.hoshino.cti.util.CommonUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.concurrent.atomic.AtomicInteger;

public interface IIonizedCannonModule {
    int TICKS_NOT_AUTO_FIRE = 72000;
    boolean isAutoFire(@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory,@Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    boolean needCharging(@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory,@Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    boolean hasMagazine(@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory,@Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    float getFluidMultiplier(int boostLevel, @Nullable IToolStackView tool, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    float getDamageMultiplier(int boostLevel,@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    float getCooldownSpeed(int boostLevel,@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    float getChargeSpeed(int boostLevel,@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    float getLength(int boostLevel,@Nullable IToolStackView tool,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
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
    default int getTicksMaxCharge(IToolStackView tool,IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot,@Nullable Player player){
        float speed = getChargeSpeed(slot.boostLevel,tool,inventory,slot);
        float ticks = (20f/speed) / tool.getStats().get(ToolStats.ATTACK_SPEED);
        if (ticks<10) ticks = 3f+ticks*0.7f;
        if (player!=null)
            ticks = Math.min(ticks,getPlayerAttackDelay(player,speed));
        return Math.round(ticks);
    }
    int getMagazineSize(int boostLevel,IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    void onUseTick(Level level, Player player, IToolStackView tool, int chargeRemaining,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    void onFinishUsing(IToolStackView tool, Level level, Player player,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    void onReleaseUsing(ItemStack stack, Level level, Player player, int timeLeft,@Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    @Nullable IonizedCannonProjectileEntity getEntity(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot);
    default boolean isCustomFireLogic(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot){
        return getEntity(tool,level,player,inventory,slot)==null;
    }
}
