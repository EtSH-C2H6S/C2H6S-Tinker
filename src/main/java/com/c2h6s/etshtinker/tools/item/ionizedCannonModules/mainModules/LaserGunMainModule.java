package com.c2h6s.etshtinker.tools.item.ionizedCannonModules.mainModules;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import com.c2h6s.etshtinker.Entities.IonizedLaserProjectile;
import com.c2h6s.etshtinker.init.etshtinkerEntity;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class LaserGunMainModule implements IIonizedCannonMainModule {
    @Override
    public boolean isAutoFire() {
        return true;
    }

    @Override
    public boolean needCharging() {
        return false;
    }

    @Override
    public boolean hasMagazine() {
        return false;
    }

    @Override
    public float getFluidMultiplier(int boostLevel) {
        return 0.1f*(1+boostLevel*0.15f);
    }

    @Override
    public float getDamageMultiplier(int boostLevel) {
        return 0.15f*(1+boostLevel*0.1f);
    }

    @Override
    public float getCooldownSpeed(int boostLevel) {
        return 2.5f*(1+boostLevel*0.075f);
    }

    @Override
    public float getChargeSpeed(int boostLevel) {
        return 1;
    }

    @Override
    public float getLength(int boostLevel) {
        return 1.25f*(1+boostLevel*0.1f);
    }

    @Override
    public int getMagazineSize(int boostLevel) {
        return 0;
    }

    @Override
    public void onUseTick(Level level, Player player, IToolStackView tool, int chargeRemaining, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {

    }

    @Override
    public void onFinishUsing(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {

    }

    @Override
    public void onReleaseUsing(ItemStack stack, Level level, Player player, int timeLeft, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {

    }

    @Override
    public @Nullable IonizedCannonProjectileEntity getEntity(IToolStackView tool, Level level, Player player, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return new IonizedLaserProjectile(etshtinkerEntity.IONIZED_LASER.get(),level);
    }
}
