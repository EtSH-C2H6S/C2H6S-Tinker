package com.c2h6s.etshtinker.Entities;

import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.init.etshtinkerHook;
import com.c2h6s.etshtinker.tools.FluidSpecial;
import com.c2h6s.etshtinker.tools.FluidSpecialManager;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.util.attackUtil;
import com.c2h6s.etshtinker.util.vecCalc;
import io.netty.util.collection.IntObjectHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.Util;

import static com.c2h6s.etshtinker.etshtinker.EtSHrnd;

public class IonizedCannonProjectileEntity extends Projectile {
    protected IonizedCannonProjectileEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }
    public FluidStack fluidStack;
    public @Nullable FluidSpecial fluidSpecial;
    public ToolStack tool;
    public IonizedCannon.IonizedCannonModuleInventory inventory;
    public float damage =0;
    public IntOpenHashSet hitList = new IntOpenHashSet();
    public boolean firstHit = true;
    public float scatter = 0;
    public float criticalRate=0f;
    public static final EntityDataAccessor<Boolean> KEY_IS_CRITICAL = SynchedEntityData.defineId(IonizedCannonProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Float> KEY_SCALE = SynchedEntityData.defineId(IonizedCannonProjectileEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> KEY_LENGTH = SynchedEntityData.defineId(IonizedCannonProjectileEntity.class, EntityDataSerializers.FLOAT);
    @Override
    protected void defineSynchedData() {
        this.entityData.define(KEY_SCALE,1f);
        this.entityData.define(KEY_LENGTH,1f);
        this.entityData.define(KEY_IS_CRITICAL,false);
    }
    @Override
    public boolean isNoGravity() {
        return true;
    }

    public boolean isCritical(){
        return this.entityData.get(KEY_IS_CRITICAL);
    }
    public void setCritical(boolean b){
        this.entityData.set(KEY_IS_CRITICAL,b);
    }

    public float getScale(){
        return this.entityData.get(KEY_SCALE);
    }
    public void setScale(float f){
        this.entityData.set(KEY_SCALE,f);
    }

    public float getLength(){
        return this.entityData.get(KEY_LENGTH);
    }
    public void setLength(float f){
        this.entityData.set(KEY_LENGTH,f);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    public void shootByPlayer(IToolStackView tool, Level level, Player player, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot, IonizedCannon.ShootTypes shootType, FluidStack fluid, float damage, float length, float scatter, float scale){
        this.setLength(length);
        this.setScale(scale);
        this.setOwner(player);
        this.setDeltaMovement(player.getLookAngle());
        this.tool = (ToolStack) tool;
        this.damage = damage;
        this.fluidSpecial = FluidSpecialManager.getFluidSpecial(fluid.getFluid());
        this.setPos(player.getEyePosition().x, player.getEyePosition().y - 0.5 * this.getBbHeight(), player.getEyePosition().z);
        this.scatter = scatter;
        this.inventory = inventory;
        if (this.fluidSpecial!=null)
            fluidSpecial.onProjectileLaunch(player,tool,this);
        this.scatterLaunchDirection();
    }

    public void scatterLaunchDirection(){
        this.setDeltaMovement(vecCalc.getScatteredVec3(this.getDeltaMovement(),Math.tan(Math.toRadians(this.scatter))));
    }

    public void hitEntity(Entity entity, float damage){
        if (entity instanceof LivingEntity living){
            if (this.getOwner()==null){
                living.hurt(DamageSource.mobAttack(living),damage);
            }else if (this.getOwner() instanceof Player attacker){
                boolean isCrit =this.isCritical();
                for (ModifierEntry modifier : tool.getModifierList()) {
                    modifier.getHook(etshtinkerHook.PLASMA_EXPLOSION_HIT).beforePlasmaExplosionHit(tool,living,this,isCrit);
                }
                living.invulnerableTime = 0;
                if (this.inventory.hasItem(etshtinkerItems.SONIC_UNIVERSAL_MODULE.get()))
                    entity.hurt(DamageSource.sonicBoom(attacker),this.damage);
                else attackUtil.attackEntity(tool, attacker, InteractionHand.MAIN_HAND, living, ()->1, false, Util.getSlotType(InteractionHand.MAIN_HAND), damage, isCrit, true, true, true, 0);
                living.invulnerableTime = 0;
                if (this.fluidSpecial!=null)
                    this.fluidSpecial.applyAfterHit(attacker,this.tool,living,this.damage,this.firstHit,this);
                for (ModifierEntry modifier : tool.getModifierList()) {
                    modifier.getHook(etshtinkerHook.PLASMA_EXPLOSION_HIT).afterPlasmaExplosionHit(tool,living,this,isCrit);
                }
            }
        }else if (this.getOwner() instanceof LivingEntity attacker){
            entity.hurt(DamageSource.mobAttack(attacker),damage);
        }
        firstHit = false;
    }

    @Override
    public void tick() {
        if (this.firstTick)
            this.setCritical(this.isCritical()||random.nextFloat()<=this.criticalRate);
        super.tick();
    }

    @Override
    public boolean canHitEntity(Entity targets) {
        Entity entity =this.getOwner();
        if (entity==null){
            return false;
        }
        return targets instanceof LivingEntity && targets.isAlive() && targets != this.getOwner() && !hitList.contains(targets.getId()) && !(targets instanceof Player);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }
}
