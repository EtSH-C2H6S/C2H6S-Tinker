package com.c2h6s.etshtinker.Mapping;

import com.c2h6s.etshtinker.recipes.IonizedCannonRecipe;
import com.c2h6s.etshtinker.tools.FluidSpecial;
import com.c2h6s.etshtinker.tools.FluidSpecialManager;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.ForgeRegistries;


import static com.c2h6s.etshtinker.init.etshtinkerFluids.moltenExoAlloy.*;
import static com.c2h6s.etshtinker.init.etshtinkerFluids.etshtinkerFluidAdastra.*;
import static com.c2h6s.etshtinker.init.etshtinkerParticleType.*;
import static slimeknights.tconstruct.fluids.TinkerFluids.*;
import static net.minecraft.world.level.material.Fluids.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ionizerFluidMap {
    public static Map<Fluid, SimpleParticleType> fluidParts =new HashMap<>();
    public static Map<Fluid, Float> fluidDmg =new HashMap<>();
    public static Map<Fluid, String> fluidSpecial =new HashMap<>();
    public static void extendMap(){

        fluidParts.put(moltenCopper.get(),plasmaexplosiongreen.get());
        fluidDmg.put(moltenCopper.get(),1.5f);
        fluidParts.put(moltenConstantan.get(),plasmaexplosiongreen.get());
        fluidDmg.put(moltenConstantan.get(),1.7f);
        fluidParts.put(moltenBronze.get(),plasmaexplosiongreen.get());
        fluidDmg.put(moltenBronze.get(),1.62f);
        fluidParts.put(moltenBrass.get(),plasmaexplosiongreen.get());
        fluidDmg.put(moltenBrass.get(),1.66f);
        fluidParts.put(moltenIron.get(),plasmaexplosionred.get());
        fluidDmg.put(moltenIron.get(),2.25f);
        fluidParts.put(moltenInvar.get(),plasmaexplosionred.get());
        fluidDmg.put(moltenInvar.get(),2.58f);
        fluidParts.put(moltenSteel.get(),plasmaexplosionred.get());
        fluidDmg.put(moltenSteel.get(),2.9f);
        fluidParts.put(moltenGold.get(),plasmaexplosionyellow.get());
        fluidDmg.put(moltenGold.get(),2.78f);
        fluidParts.put(moltenElectrum.get(),plasmaexplosionyellow.get());
        fluidDmg.put(moltenElectrum.get(),3.11f);
        fluidParts.put(moltenCobalt.get(),plasmaexplosionblue.get());
        fluidDmg.put(moltenCobalt.get(),3.05f);
        fluidParts.put(moltenNetherite.get(),plasmaexplosionorange.get());
        fluidDmg.put(moltenNetherite.get(),3.7f);
        fluidParts.put(moltenAmethystBronze.get(),plasmaexplosionpurple.get());
        fluidDmg.put(moltenAmethystBronze.get(),2.5f);
        fluidSpecial.put(moltenAmethystBronze.get(),"magic_damage");
        fluidParts.put(moltenDiamond.get(),plasmaexplosioncyan.get());
        fluidDmg.put(moltenDiamond.get(),2.7f);
        fluidParts.put(moltenEmerald.get(),plasmaexplosiongreen.get());
        fluidDmg.put(moltenEmerald.get(),2.7F);
        fluidParts.put(moltenEnder.get(),plasmaexplosionpurple.get());
        fluidDmg.put(moltenEnder.get(),4.05f);
        fluidSpecial.put(moltenEnder.get(),"random_scatter");
        fluidParts.put(scorchedStone.get(),plasmaexplosionorange.get());
        fluidDmg.put(scorchedStone.get(),1.7f);
        fluidSpecial.put(scorchedStone.get(),"burn");
        fluidParts.put(searedStone.get(),plasmaexplosionorange.get());
        fluidDmg.put(searedStone.get(),1.7f);
        fluidSpecial.put(searedStone.get(),"burn");
        fluidParts.put(moltenManyullyn.get(),plasmaexplosionpurple.get());
        fluidDmg.put(moltenManyullyn.get(),4f);
        fluidParts.put(blazingBlood.get(),plasmaexplosionyellow.get());
        fluidDmg.put(blazingBlood.get(),1.85f);
        fluidSpecial.put(blazingBlood.get(),"burn");
        fluidParts.put(moltenLead.get(),plasmaexplosionpurple.get());
        fluidDmg.put(moltenLead.get(),2.1f);
        fluidSpecial.put(moltenLead.get(),"poison");

        fluidParts.put(LAVA,plasmaexplosionorange.get());
        fluidDmg.put(LAVA,1.15f);
        fluidSpecial.put(LAVA,"burn");
    }
    public static void extendMapAdAstra(){
        fluidParts.put(molten_meteoralloy.get(),plasmaexplosionorange.get());
        fluidDmg.put(molten_meteoralloy.get(),3.5f);
        fluidSpecial.put(molten_meteoralloy.get(),"explosion");
        fluidParts.put(molten_stellaralloy.get(),plasmaexplosionyellow.get());
        fluidDmg.put(molten_stellaralloy.get(),4.5f);
        fluidSpecial.put(molten_stellaralloy.get(),"explosion");
    }
    public static void extendMapExoalloy(){
        fluidParts.put(molten_exo_alloy.get(),plasmaexplosiongreen.get());
        fluidDmg.put(molten_exo_alloy.get(),24f);
        FluidSpecialManager.addFluidSpecial(molten_exo_alloy.get(), FluidSpecial.ELEMENTAL);
    }
    public static List<IonizedCannonRecipe> getIonizerRecipes(){
        List<IonizedCannonRecipe> recipes=new ArrayList<>();
        for(Fluid fluid:fluidParts.keySet()){
            recipes.add(new IonizedCannonRecipe(new ResourceLocation("etshtinker", ForgeRegistries.FLUIDS.getKey(fluid).getPath()) ,fluid,getFluidDamage(fluid), FluidSpecialManager.getFluidSpecial(fluid),getFluidparticle(fluid)));
        }
        return recipes;
    }
    public static float getFluidDamage(Fluid fluid){
        if (fluidDmg.containsKey(fluid)) {
            return fluidDmg.get(fluid);
        }
        else return 2;
    }
    public static SimpleParticleType getFluidparticle(Fluid fluid){
        return fluidParts.getOrDefault(fluid, plasmaexplosionpurple.get());
    }
    public static String getFluidSpecial(Fluid fluid){
        return fluidSpecial.getOrDefault(fluid, null);
    }
}
