package com.c2h6s.etshtinker.Entities;

import cofh.core.init.CoreMobEffects;
import com.c2h6s.etshtinker.Mapping.ionizerFluidMap;
import com.c2h6s.etshtinker.init.ItemReg.etshtinkerThermalMaterial;
import com.c2h6s.etshtinker.init.etshtinkerEffects;
import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.init.etshtinkerEntity;
import com.c2h6s.etshtinker.init.etshtinkerHook;
import com.c2h6s.etshtinker.init.etshtinkerParticleType;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.util.attackUtil;
import mekanism.api.MekanismAPI;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.Util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static com.c2h6s.etshtinker.etshtinker.EtSHrnd;
import static com.c2h6s.etshtinker.util.modloaded.Cofhloaded;
import static com.c2h6s.etshtinker.util.modloaded.Mekenabled;
import static com.c2h6s.etshtinker.util.vecCalc.*;

public class plasmaexplosionentity extends IonizedCannonProjectileEntity {
    public SimpleParticleType particle = null;
    public String special =null;
    public List<Entity> entityToHit = new ArrayList<>();
    public List<ItemEntity> chromaPlate = new ArrayList<>();
    private final SecureRandom random =EtSHrnd();
    public List<SimpleParticleType> lsp=List.of(
            etshtinkerParticleType.plasmaexplosionred.get(),
            etshtinkerParticleType.plasmaexplosionorange.get(),
            etshtinkerParticleType.plasmaexplosionyellow.get(),
            etshtinkerParticleType.plasmaexplosionlime.get(),
            etshtinkerParticleType.plasmaexplosiongreen.get(),
            etshtinkerParticleType.plasmaexplosioncyan.get(),
            etshtinkerParticleType.plasmaexplosionblue.get(),
            etshtinkerParticleType.plasmaexplosionpurple.get()
            );
    public List<AABB> aabbList =new ArrayList<>(List.of());
    public void getBaseDamage(Float damage){
        this.damage =damage;
    }

    public plasmaexplosionentity(EntityType<? extends IonizedCannonProjectileEntity> p_37248_, Level p_37249_) {
        super(p_37248_, p_37249_);
    }
    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 12) {
            this.discard();
        }
        if (tickCount >= 1) {
            if (tickCount == 1) {
                Level world = this.level;
                float range = getLength();
                Vec3 vec3 = getUnitizedVec3(this.getDeltaMovement());
                if (special != null && special.equals("tracking")) {
                    Vec3 vec31 = getUnitizedVec3(Entity1ToEntity2(this, getNearestLiEnt((float) range, this, this.level)));
                    if (getMold(vec3)!=0) {
                        vec3 = vec31;
                    }
                }
                Vec3 pos = new Vec3(this.getX(), this.getY(), this.getZ());
                if (range > 0 && particle != null) {
                    int i = 0;
                    while (i < range) {
                        i += 1;
                        if (special != null && (special.equals("elemental") || special.equals("nova_radiation")||special.equals("quark"))) {
                            this.particle = lsp.get(random.nextInt(8));
                        }
                        double x = pos.x + i * vec3.x;
                        double y = pos.y + 0.5 * this.getBbHeight() + i * vec3.y;
                        double z = pos.z + i * vec3.z;
                        if (i <= 48&&i%2==0) {
                            if (!world.isClientSide) {
                                ((ServerLevel) world).sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
                            }
                        }
                        AABB aabb = new AABB(x + 1.25 * getScale(), y + 0.5 + 1.25 * getScale(), z + 1.25 * getScale(), x - 1.25 * getScale(), y - 1.25 * getScale() + 0.5, z - 1.25 * getScale());
                        world.getEntitiesOfClass(ItemEntity.class,aabb,itemEntity -> itemEntity.getItem().is(etshtinkerThermalMaterial.activated_chroma_plate.get())&&!chromaPlate.contains(itemEntity)).forEach(itemEntity -> {
                            processChromaPlate(itemEntity);
                            chromaPlate.add(itemEntity);
                        });
                        entityToHit.addAll(world.getEntitiesOfClass(Entity.class,aabb, living->this.canHitEntity(living)&&!entityToHit.contains(living)));
                        if (special != null && (special.equals("random_scatter") || special.equals("entropic"))) {
                            vec3 = getScatteredVec3(vec3, 0.25);
                        }
                    }
                }
            }
            if (this.tickCount==8){
                entityToHit.forEach(entity -> this.hitEntity(entity,this.damage));
            }
        }
    }

    public void processChromaPlate(ItemEntity entity){
        if (special != null && special.equals("elemental") && Cofhloaded) {
            if (entity.getItem().getItem().equals(etshtinkerThermalMaterial.activated_chroma_plate.get())) {
                entity.getPersistentData().putInt("progress", entity.getPersistentData().getInt("progress") + (int) this.damage);
                entity.playSound(SoundEvents.FIREWORK_ROCKET_BLAST_FAR, 1.25f, 1.25f);
            }
        }
    }

    @Override
    public void shootByPlayer(IToolStackView tool, Level level, Player player, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot, IonizedCannon.ShootTypes shootType, FluidStack fluid, float damage, float length, float scatter, float scale) {
        super.shootByPlayer(tool, level, player, inventory, slot, shootType, fluid, damage, length, scatter, scale);
        this.particle = ionizerFluidMap.getFluidparticle(fluid.getFluid());
        if (IonizedCannon.getFluidBaseComsumption(fluid) <= 10 && random.nextFloat() < 0.25f) {
            this.setCritical(true);
        }
        player.level.playSound(null,player,SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1, 1);
    }
}
