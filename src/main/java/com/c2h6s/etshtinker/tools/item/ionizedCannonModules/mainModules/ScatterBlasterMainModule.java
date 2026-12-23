package com.c2h6s.etshtinker.tools.item.ionizedCannonModules.mainModules;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import com.c2h6s.etshtinker.Entities.ScatterBlasterProjectile;
import com.c2h6s.etshtinker.init.etshtinkerEntity;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicMainModuleItem;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import static slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper.TANK_HELPER;

public class ScatterBlasterMainModule implements IIonizedCannonMainModule {
    @Override
    public boolean isAutoFire(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot) {
        return true;
    }

    @Override
    public boolean isAutoFire() {
        return true;
    }

    @Override
    public boolean needCharging(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot) {
        return true;
    }

    @Override
    public boolean needCharging() {
        return true;
    }

    @Override
    public boolean hasMagazine(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot) {
        return true;
    }

    @Override
    public boolean hasMagazine() {
        return true;
    }

    @Override
    public float getFluidMultiplier(int boostLevel) {
        return 2*(1+0.25f*boostLevel);
    }

    @Override
    public float getDamageMultiplier(int boostLevel) {
        return 0.1f*(1+0.1f*boostLevel);
    }

    @Override
    public float getCooldownSpeed(int boostLevel) {
        return 0.3f*(1+0.04f*boostLevel);
    }

    @Override
    public float getChargeSpeed(int boostLevel) {
        return 0.64f*(1+0.25f*boostLevel);
    }

    @Override
    public float getLength(int boostLevel) {
        return 0.2f*(1+0.4f*boostLevel);
    }

    @Override
    public int getMagazineSize(int boostLevel) {
        return 4+boostLevel*2;
    }

    @Override
    public void onUseTick(Level level, Player player, IToolStackView tool, int chargeRemaining, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        if (inventory == null || slot == null) return;
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof IonizedCannon cannon) || !(slot.moduleItem instanceof BasicMainModuleItem moduleItem)) return;
        int total = this.getTicksMaxCharge(tool,inventory,slot,null);
        if (total <= 0) return;
        int elapsed = total - chargeRemaining;
        double threshold = 0.8 * total;
        if (elapsed >= threshold && elapsed - 1 < threshold) {
            ToolStack toolStack = (ToolStack) tool;
            int consumption = IonizedCannon.getConsumption(toolStack, player, TANK_HELPER.getFluid(toolStack), inventory, slot, this);
            cannon.createPlasmaExplosion(toolStack, held, level, player, 0, moduleItem, this, inventory, slot, IonizedCannon.ShootTypes.ON_USING, consumption);
        }
    }

    @Override
    public void onFinishUsing(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {

    }

    @Override
    public void onReleaseUsing(ItemStack stack, Level level, Player player, int timeLeft, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {

    }

    @Override
    public IonizedCannonProjectileEntity getEntity(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return new ScatterBlasterProjectile(etshtinkerEntity.SCATTER_BLASTER.get(),level);
    }
}
