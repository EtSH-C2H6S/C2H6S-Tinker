package com.c2h6s.etshtinker.hooks;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Collection;

public interface PlasmaExplosionCreateModifierHook {
    IonizedCannonProjectileEntity plasmaExplosionCreate(IToolStackView tool, FluidStack fluidStack, Player player, IonizedCannonProjectileEntity explosion,boolean primary);
    record AllMerger(Collection<PlasmaExplosionCreateModifierHook> modules) implements PlasmaExplosionCreateModifierHook {
        @Override
        public IonizedCannonProjectileEntity plasmaExplosionCreate(IToolStackView tool, FluidStack fluidStack, Player player, IonizedCannonProjectileEntity explosion,boolean primary) {
            for (PlasmaExplosionCreateModifierHook module:this.modules){
                explosion=module.plasmaExplosionCreate(tool,fluidStack,player,explosion,primary);
            }
            return explosion;
        }
    }
}
