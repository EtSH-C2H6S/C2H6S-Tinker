package com.c2h6s.etshtinker.tools;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public abstract class FluidSpecial {
    public final String id;

    protected FluidSpecial(String id) {
        this.id = id;
    }

    public abstract void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, IonizedCannonProjectileEntity entity);
    public abstract void onProjectileTick(Player player, IToolStackView tool, IonizedCannonProjectileEntity entity, int tickCount);
}
