package com.c2h6s.etshtinker.tools.item.ionizedCannonModules;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import com.c2h6s.etshtinker.Entities.plasmaexplosionentity;
import com.c2h6s.etshtinker.init.etshtinkerEntity;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModule;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class SonicBoomModule implements IIonizedCannonModule {
    @Override
    public boolean isAutoFire(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot) {
        return false;
    }

    @Override
    public boolean needCharging(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot) {
        return true;
    }

    @Override
    public boolean hasMagazine(IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory,IonizedCannon.IonizedCannonModuleSlot slot) {
        return true;
    }

    @Override
    public float getFluidMultiplier(int boostLevel, @Nullable IToolStackView tool, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return 2*(1+boostLevel*0.2f);
    }

    @Override
    public float getDamageMultiplier(int boostLevel, @Nullable IToolStackView tool, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return 4*(1+boostLevel*0.1f);
    }

    @Override
    public float getCooldownSpeed(int boostLevel, @Nullable IToolStackView tool, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return 0.5f*(1+boostLevel*0.1f);
    }

    @Override
    public float getChargeSpeed(int boostLevel, @Nullable IToolStackView tool, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return 0.25f*(1+boostLevel*0.125f);
    }

    @Override
    public float getLength(int boostLevel, @Nullable IToolStackView tool, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return 0.75f*(1+boostLevel*0.1f);
    }

    @Override
    public int getMagazineSize(int boostLevel, IToolStackView tool, IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        return 3+boostLevel;
    }

    @Override
    public void onUseTick(Level level, Player player, IToolStackView tool, int chargeRemaining, @Nullable IonizedCannon.IonizedCannonModuleInventory inventory, @Nullable IonizedCannon.IonizedCannonModuleSlot slot) {
        if (!this.isAutoFire(tool,inventory,slot)&&TICKS_NOT_AUTO_FIRE - chargeRemaining == getTicksMaxCharge(tool,inventory,slot,player)) {
            player.playSound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1, 1);
            Vec3 pos = player.getEyePosition();
            Vec3 ang = player.getLookAngle();
            double x = pos.x + ang.x;
            double y = pos.y + ang.y;
            double z = pos.z + ang.z;
            level.addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, true, x, y, z, 0, 0, 0);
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
        return new plasmaexplosionentity(etshtinkerEntity.plasmaexplosionentity.get(),level);
    }

}
