package com.c2h6s.etshtinker.Entities;

import com.c2h6s.etshtinker.init.EtshtinkerModifiers;
import com.c2h6s.etshtinker.init.etshtinkerEntity;
import com.c2h6s.etshtinker.init.etshtinkerHook;
import com.c2h6s.etshtinker.init.etshtinkerToolStats;
import com.c2h6s.etshtinker.tools.item.tinker.ConstrainedPlasmaSaber;
import com.c2h6s.etshtinker.util.attackUtil;
import com.hoshino.cti.library.modifier.CtiModifierHook;
import com.hoshino.cti.library.modifier.hooks.LeftClickModifierHook;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuel;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.tools.data.ModifierIds;

import java.util.ArrayList;
import java.util.List;

import static com.c2h6s.etshtinker.etshtinker.EtSHrnd;
import static com.c2h6s.etshtinker.util.vecCalc.*;

public class PlasmaSlashEntity extends Projectile {
    public float angle ;
    public final float size =1;
    public Vec3 offset =new Vec3(0,0,0);
    public float damage=0;
    public ToolStack tool;
    public float CriticalRate;
    public boolean isCritical = false;
    public List<Entity> hitList = new ArrayList<>(List.of());
    public int hitRemain =16;
    public float echoTriggerChance = 0.25f;
    public boolean isEcho = false;
    public BlockPos clickedBlockPos = null;
    public BlockState clickedBlock = null;
    public boolean shouldProcessBlock = false;
    public boolean isSwiftEcho = false;
    @Nullable
    public MeltingFuel fuelUsed = null;
    @Nullable
    public FluidStack fluidStack = null;
    public boolean followUser = true;
    public static final EntityDataAccessor<Integer> KEY_ECHO = SynchedEntityData.defineId(PlasmaSlashEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Boolean> KEY_IS_CRITICAL = SynchedEntityData.defineId(PlasmaSlashEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> KEY_SLASH_TYPE = SynchedEntityData.defineId(PlasmaSlashEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> KEY_SLASH_SCALE = SynchedEntityData.defineId(PlasmaSlashEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> KEY_ECHO_COUNT = SynchedEntityData.defineId(PlasmaSlashEntity.class, EntityDataSerializers.INT);

    public PlasmaSlashEntity(EntityType<? extends Projectile> type,Level p_37249_) {
        super(type, p_37249_);
        this.angle = EtSHrnd().nextFloat(-15,15);
    }
    public PlasmaSlashEntity(Level p_37249_) {
        this(etshtinkerEntity.PLASMA_SLASH.get(), p_37249_);
    }
    public PlasmaSlashEntity(Level p_37249_, int slash) {
        this(p_37249_);
        this.setSlashType(slash);
    }

    public float getScale(){
        return this.entityData.get(KEY_SLASH_SCALE);
    }
    public void setScale(float scale){
        this.entityData.set(KEY_SLASH_SCALE,scale);
    }
    public int getSlashType(){
        return this.entityData.get(KEY_SLASH_TYPE);
    }
    public void setSlashType(int type){
        this.entityData.set(KEY_SLASH_TYPE,type);
    }
    public String getTexturePath(){
        return "textures/projectile/plasma_slash/plasma_slash_"+(this.isVisuallyCritical()?"powered_":"")+this.getSlashType()+"_";
    }

    public void setToolstack(ToolStack tool){
        this.tool =tool;
    }
    public boolean isVisuallyCritical(){
        return this.entityData.get(KEY_IS_CRITICAL);
    }

    public void setEcho(int value){
        this.entityData.set(KEY_ECHO,value);
    }
    public int getEcho(){
        return this.entityData.get(KEY_ECHO);
    }

    public void setEchoCount(int value){
        this.entityData.set(KEY_ECHO_COUNT,value);
    }
    public int getEchoCount(){
        return this.entityData.get(KEY_ECHO_COUNT);
    }


    @Override
    public void tick() {
        Vec3 rayVec3 =this.getDeltaMovement();
        if (this.firstTick) {
            double d0 = rayVec3.horizontalDistance();
            this.setYRot((float)(Mth.atan2(rayVec3.x, rayVec3.z) * (double)(180F / (float)Math.PI)));
            this.setXRot((float)(Mth.atan2(rayVec3.y, d0) * (double)(180F / (float)Math.PI)));

            this.isCritical = EtSHrnd().nextFloat(0, 1) <= this.CriticalRate;
            if (this.isCritical) {
                this.entityData.set(KEY_IS_CRITICAL, true);
                this.setScale(this.getScale()*1.5f);
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.25f,1.25f);
                this.echoTriggerChance += 0.5f;
            }
            else this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1,1);
        }

        if (this.tool==null&&this.getOwner() instanceof Player player){
            this.tool=ToolStack.from( player.getMainHandItem());
        }
        super.tick();
        if (this.tickCount>=5){
            this.onSlashLifeEnds();
            return;
        }
        if (this.tickCount<=1){
            return;
        }
        Entity entity =this.getOwner();
        if (entity==null){
            return;
        }
        if (entity instanceof Player player) {
            if (this.followUser) {
                Vec3 vec3 = new Vec3(rayVec3.x, rayVec3.y, rayVec3.z);
                double x = player.getX();
                double y = player.getY() + 0.5 * player.getBbHeight();
                double z = player.getZ();
                double dx = vec3.x * getScale() + offset.x;
                double dy = vec3.y * getScale() + offset.y;
                double dz = vec3.z * getScale() + offset.z;
                this.setPos(x + dx, y + dy, z + dz);
            }
            AABB aabb = this.getAttackRange();
            List<Entity> ls0 = this.level.getEntitiesOfClass(Entity.class, aabb,this::canHitEntity);
            float overCrit =Math.max( CriticalRate -1,0);
            this.hitRemain=16;
            if (!(player instanceof FakePlayer)&&this.tickCount == 3&&this.shouldProcessBlock&&this.clickedBlockPos!=null){
                this.clickedBlock = this.level.getBlockState(this.clickedBlockPos);
                for (ModifierEntry modifier : this.tool.getModifierList()) {
                    modifier.getHook(etshtinkerHook.SLASH_PROCESS_BLOCK).processBlockClicked(this.tool,player,this,this.isCritical,this.damage,this.clickedBlockPos,this.clickedBlock);
                }
            }
            if (this.tickCount == 3){
                if (this.getEchoCount()==1&&this.tool!=null&&this.getOwner() instanceof ServerPlayer serverPlayer&&this.tool.getModifierLevel(EtshtinkerModifiers.WAVE_REFRACTION.getId())>0){
                    var strength = serverPlayer.attackStrengthTicker;
                    serverPlayer.attackStrengthTicker = Integer.MAX_VALUE;
                    for(ModifierEntry entry : tool.getModifierList()) {
                        if (!entry.getId().toString().equals(CtiModifiers.ECHO_FORM.getId().toString()))
                            entry.getHook(CtiModifierHook.LEFT_CLICK).onLeftClickEmpty(tool, entry, player, level, EquipmentSlot.MAINHAND);
                    }
                    serverPlayer.attackStrengthTicker = strength;
                }
            }
            for (Entity targets : ls0) {
                if (targets instanceof LivingEntity living) {
                    for (ModifierEntry modifier : this.tool.getModifierList()) {
                        modifier.getHook(etshtinkerHook.BEFORE_SLASH_HIT).beforePlasmaSlashHit(this.tool, living, this, this.isCritical);
                    }
                    targets.invulnerableTime = 0;
                    if (!isEcho||EtSHrnd().nextFloat()<=echoTriggerChance) {
                        this.trueAttackEntity(player,living,overCrit);
                    }
                    else {
                        float criticalModifier = this.isCritical ? 1.5f+overCrit : 1.0f;
                        CriticalHitEvent hitResult = ForgeHooks.getCriticalHit(player, living, this.isCritical, criticalModifier);
                        this.isCritical = hitResult != null;
                        if (this.isCritical) {
                            criticalModifier = hitResult.getDamageModifier();
                        }
                        targets.hurt(DamageSource.playerAttack(player),this.damage*criticalModifier);
                    }
                    targets.invulnerableTime=0;
                    for (ModifierEntry modifier : this.tool.getModifierList()) {
                        modifier.getHook(etshtinkerHook.AFTER_SLASH_HIT).afterPlasmaSlashHit(this.tool, living, this, this.isCritical, this.damage);
                    }
                    hitList.add(targets);
                    this.hitRemain--;
                    if (this.hitRemain <= 0) {
                        break;
                    }
                }else if (targets != null && !hitList.contains(targets)){
                    targets.invulnerableTime = 0;
                    attackUtil.attackEntity(this.tool, player, InteractionHand.MAIN_HAND, targets, ()->1, true, Util.getSlotType(InteractionHand.MAIN_HAND), this.damage, false, true, true, true,overCrit);
                    targets.invulnerableTime=0;
                }
            }
        }
    }

    public void trueAttackEntity(Player player,LivingEntity targets,float overCrit){
        float attackDamage = this.damage;
        var context = new ToolAttackContext(player,player,InteractionHand.MAIN_HAND,targets,targets,this.isCritical,1,true);
        if (EtSHrnd().nextFloat()<=echoTriggerChance-1&&this.isEcho){
            for (ModifierEntry entry:tool.getModifierList()){
                attackDamage = entry.getHook(ModifierHooks.MELEE_DAMAGE).getMeleeDamage(tool,entry,context,damage,attackDamage);
            }
        }
        attackUtil.attackEntity(this.tool, player, InteractionHand.MAIN_HAND, targets, () -> 1, true, Util.getSlotType(InteractionHand.MAIN_HAND), attackDamage, this.isCritical, true, true, true, overCrit);
    }

    public AABB getAttackRange(){
        Vec3 rayVec3 =this.getDeltaMovement();
        Vec3 vec3 = new Vec3(rayVec3.x, rayVec3.y, rayVec3.z);
        double dy = vec3.y * getScale()+offset.y;
        return this.getBoundingBox().expandTowards(vec3.scale(this.getScale())).expandTowards(vec3.scale(-this.getScale())).expandTowards(new Vec3(0,dy,0).cross(vec3)).expandTowards(new Vec3(0,-dy,0).cross(vec3));
    }

    public void onSlashLifeEnds(){
        if (tryEchoSlash()) return;
        if (getEcho()<=0&&this.fluidStack!=null){
            swiftEcho();
        }
        this.discard();
    }
    public boolean tryEchoSlash(){
        if (getEcho()>0) {
            if (!isEcho) this.isEcho = true;
            this.setEchoCount(this.getEchoCount()+1);
            this.tickCount = 2;
            this.setEcho(getEcho() - 1);
            if (!this.level.isClientSide) {
                this.hitList.clear();
                if (this.isCritical) {
                    this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, 1.25f);
                } else this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, 1);
            }
            return true;
        }
        return false;
    }
    public void swiftEcho(){
        if (!this.isSwiftEcho&&tool!=null&&tool.getModifierLevel(EtshtinkerModifiers.SWIFT_ECHO.getId())>0&&this.getOwner() instanceof ServerPlayer player){
            PlasmaSlashEntity slash =new PlasmaSlashEntity(level,this.getSlashType());
            slash.damage=this.damage;
            slash.setOwner(player);
            slash.setDeltaMovement(player.getLookAngle());
            slash.setScale(this.getScale());
            slash.setToolstack(this.tool);
            slash.fuelUsed = this.fuelUsed;
            slash.CriticalRate=this.CriticalRate;
            if (this.clickedBlockPos!=null){
                slash.clickedBlockPos = this.clickedBlockPos;
            }
            slash.echoTriggerChance = this.echoTriggerChance;
            double x =player.getLookAngle().x;
            double y =player.getLookAngle().y;
            double z =player.getLookAngle().z;
            slash.setPos(player.getX()+x*1.5,player.getY()+0.6*player.getBbHeight()+y*1.5,player.getZ()+z*1.5);
            for (ModifierEntry modifier : tool.getModifierList()) {
                slash = modifier.getHook(etshtinkerHook.SLASH_CREATE).plasmaSlashCreate(tool, fluidStack, player, slash);
            }
            slash.setEcho(this.getEcho());
            slash.setEchoCount(this.getEchoCount());
            slash.isEcho=this.isEcho;
            slash.isCritical=this.isCritical;
            slash.isSwiftEcho = true;
            level.addFreshEntity(slash);
        }
    }

    @Override
    protected boolean canHitEntity(Entity targets) {
        Entity entity =this.getOwner();
        if (entity==null){
            return false;
        }
        return targets instanceof LivingEntity && targets.isAlive() && targets != this.getOwner() && !hitList.contains(targets) && !(targets instanceof Player);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(KEY_ECHO,0);
        this.entityData.define(KEY_IS_CRITICAL,false);
        this.entityData.define(KEY_SLASH_TYPE,0);
        this.entityData.define(KEY_SLASH_SCALE,1f);
        this.entityData.define(KEY_ECHO_COUNT,0);
    }
}
