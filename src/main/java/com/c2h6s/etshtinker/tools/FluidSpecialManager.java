package com.c2h6s.etshtinker.tools;

import com.c2h6s.etshtinker.Mapping.ionizerFluidMap;
import net.minecraft.world.level.material.Fluid;

import java.util.concurrent.ConcurrentHashMap;

public class FluidSpecialManager {
    private static final ConcurrentHashMap<Fluid,FluidSpecial> FLUID_SPECIAL_MAP = new ConcurrentHashMap<>();
    public static void initMap(){
        ionizerFluidMap.fluidSpecial.forEach((fluid, s) -> {
            if (s.equals("magic_damage"))
                addFluidSpecial(fluid,FluidSpecial.MAGIC_DAMAGE);
            if (s.equals("burn"))
                addFluidSpecial(fluid,FluidSpecial.FIERY);
            if (s.equals("explosion"))
                addFluidSpecial(fluid,FluidSpecial.EXPLOSION);
            if (s.equals("corrosive"))
                addFluidSpecial(fluid,FluidSpecial.CORROSIVE);
            if (s.equals("elemental"))
                addFluidSpecial(fluid,FluidSpecial.ELEMENTAL);
            if (s.equals("tracking"))
                addFluidSpecial(fluid,FluidSpecial.TRACKING);
            if (s.equals("random_scatter"))
                addFluidSpecial(fluid,FluidSpecial.RANDOM_SCATTER);
            if (s.equals("ionize"))
                addFluidSpecial(fluid,FluidSpecial.IONIZE);
        });
    }
    public static void addFluidSpecial(Fluid fluid, FluidSpecial special){
        FLUID_SPECIAL_MAP.put(fluid,special);
    }
    public static FluidSpecial getFluidSpecial(Fluid fluid){
        return FLUID_SPECIAL_MAP.get(fluid);
    }
}
