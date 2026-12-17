package com.c2h6s.etshtinker.Entities;

import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.hoshino.cti.util.AttackUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class IonizedLaserProjectile extends IonizedCannonProjectileEntity{
    public IonizedLaserProjectile(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    public static final EntityDataAccessor<Boolean> DATA_RENDER = SynchedEntityData.defineId(IonizedLaserProjectile.class, EntityDataSerializers.BOOLEAN);
    public boolean readyToRender(){
        return this.entityData.get(DATA_RENDER);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_RENDER,false);
    }

    @Override
    public void tick() {
        if (!this.level.isClientSide) {
            if (this.firstTick && this.tool != null && this.getOwner() instanceof Player player) {
                this.tickCount = 0;
                Vec3 initialPos = new Vec3(this.getX(),this.getY(),this.getZ());
                double distance =this.getLength();
                float scale = 1;
                Vec3 direction = this.getDeltaMovement().normalize();
                Vec3 step = direction.scale(scale*0.5);
                this.setDeltaMovement(step);
                Vec3 end = null;
                HitResult hitResult = this.level.clip(new ClipContext(initialPos, initialPos.add(direction.scale(distance)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
                AABB fullBeamBox = new AABB(initialPos, initialPos.add(direction.scale(distance))).inflate(scale);
                List<Entity> candidates = this.level.getEntitiesOfClass(Entity.class, fullBeamBox, this::canHitEntity);
                if (!candidates.isEmpty()) {
                    for (double i = 0; i <= distance; i += scale * 0.5) {
                        Vec3 pos = initialPos.add(direction.scale(i));
                        AABB aabb = new AABB(pos.x - scale * 0.5, pos.y - scale * 0.5, pos.z - scale * 0.5, pos.x + scale * 0.5, pos.y + scale * 0.5, pos.z + scale * 0.5).expandTowards(step);
                        for (Entity entity : candidates) {
                            if (entity instanceof LivingEntity living && this.canHitEntity(entity) && entity.getBoundingBox().intersects(aabb)) {
                                AttackUtil.attackEntity(tool, player, InteractionHand.MAIN_HAND, entity, () -> 1, false, EquipmentSlot.MAINHAND, true, damage, 1f);
                                if (hitResult.getType() != HitResult.Type.ENTITY) hitResult = new EntityHitResult(living, pos.add(step.scale(0.5)));
                                hitList.add(entity.getId());
                            }
                        }
                        end = pos.add(step.scale(0.5));
                    }
                } else {
                    end = initialPos.add(direction.scale(distance)).add(step.scale(0.5));
                }
                if (hitResult.getType()== HitResult.Type.MISS){
                    Vec3 path = direction.scale(distance);
                    Vec3 offset = player.getLookAngle().cross(new Vec3(0,1,0)).normalize().scale(0.6f);
                    Vec3 newDirection = path.subtract(offset).normalize();
                    this.setDeltaMovement(newDirection);
                    this.setPos(initialPos.add(offset));
                    this.xOld=this.getX();
                    this.yOld=this.getY();
                    this.zOld=this.getZ();
                    this.entityData.set(DATA_RENDER,true);
                } else {
                    Vec3 path;
                    if (end!=null) path = end.subtract(initialPos);
                    else path = hitResult.getLocation().subtract(initialPos);
                    Vec3 offset = player.getLookAngle().cross(new Vec3(0.01,1,0.01)).normalize().scale(0.6f);
                    Vec3 newDirection = path.subtract(offset).normalize();
                    this.setDeltaMovement(newDirection);
                    this.setPos(initialPos.add(offset));
                    this.xOld=this.getX();
                    this.yOld=this.getY();
                    this.zOld=this.getZ();
                    this.entityData.set(DATA_RENDER,true);
                }
            }
            if (this.tickCount >= 9) {
                this.discard();
            }
        }
        super.tick();
    }

    @Override
    public void shootByPlayer(IToolStackView tool, Level level, Player player, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot, IonizedCannon.ShootTypes shootType, FluidStack fluid, float damage, float length, float scatter, float scale) {
        super.shootByPlayer(tool, level, player, inventory, slot, shootType, fluid, damage, length, scatter, scale);
        player.level.playSound(null,player, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("cataclysm:harbinger_laser")), SoundSource.PLAYERS, 0.5f, 1.25f);
    }
}
