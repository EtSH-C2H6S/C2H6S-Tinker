package com.c2h6s.etshtinker.Entities;

import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.network.packet.ScatterFlamePacket;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.util.vecCalc;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.network.PacketDistributor;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScatterBlasterProjectile extends IonizedCannonProjectileEntity {
    public Vec3 launchPos = Vec3.ZERO;
    public int hitRemains = 8;

    public ScatterBlasterProjectile(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    @Override
    public void shootByPlayer(IToolStackView tool, Level level, Player player, IonizedCannon.IonizedCannonModuleInventory inventory, IonizedCannon.IonizedCannonModuleSlot slot, IonizedCannon.ShootTypes shootType, FluidStack fluid, float damage, float length, float scatter, float scale) {
        if (!fluid.getFluid().is(TinkerTags.Fluids.METAL_TOOLTIPS)) damage*=0.5f;
        super.shootByPlayer(tool, level, player, inventory, slot, shootType, fluid, damage, length, scatter + 12, scale);
        this.launchPos = this.position();
        var offset = player.getLookAngle().cross(new Vec3(0.01,1,0.001)).normalize().scale(0.25f);
        level.playSound(null,player, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS,1.5f,1);
        level.playSound(null,player, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS,1.5f,1);
        if (length>2) this.scatter/= (float) Math.sqrt(length/2f);
        if (!level.isClientSide) {
            Vec3 direction = vecCalc.getUnitizedVec3(this.getDeltaMovement());
            packetHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new ScatterFlamePacket(this.launchPos.add(offset).add(0,-0.025,0), direction, length * 0.2f, this.scatter));
        }

    }

    @Override
    public void scatterLaunchDirection() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 6) {
            this.discard();
        }
        if (!this.level.isClientSide && this.tickCount == 1) {
            this.attackSweep();
        }
    }

    private void attackSweep() {
        Level world = this.level;
        float range = this.getLength();
        Vec3 axis = vecCalc.getUnitizedVec3(this.getDeltaMovement());
        if (range <= 0 || axis.lengthSqr() <= 0) return;
        double tan = Math.tan(Math.toRadians(this.scatter));
        List<Entity> candidates = new ArrayList<>();
        int i = 0;
        while (i < range) {
            i++;
            double half = 0.75 + i * tan;
            double x = this.launchPos.x + i * axis.x;
            double y = this.launchPos.y + i * axis.y;
            double z = this.launchPos.z + i * axis.z;
            AABB aabb = new AABB(x + half, y + half, z + half, x - half, y - half, z - half);
            world.getEntitiesOfClass(Entity.class, aabb, entity -> this.canHitEntity(entity) && !candidates.contains(entity)).forEach(candidates::add);
        }
        Entity owner = this.getOwner();
        if (owner != null) {
            candidates.sort(Comparator.comparingDouble(owner::distanceToSqr));
        } else {
            candidates.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(this.launchPos.x, this.launchPos.y, this.launchPos.z)));
        }
        for (Entity entity : candidates) {
            if (this.hitRemains <= 0) break;
            double percent = this.getOcclusionPercent(entity);
            if (percent <= 0) continue;
            int hits = Math.max(1, Math.round((float) (percent * this.hitRemains)));
            hits = Math.min(hits, this.hitRemains);
            for (int j = 0; j < hits && this.hitRemains > 0; j++) {
                this.hitEntity(entity, this.damage);
                this.hitRemains--;
            }
        }
        if (this.hitRemains <= 0) {
            this.discard();
        }
    }

    private double getOcclusionPercent(Entity entity) {
        Vec3 axis = vecCalc.getUnitizedVec3(this.getDeltaMovement());
        if (axis.lengthSqr() <= 0) return 0;
        Vec3 rel = entity.getBoundingBox().getCenter().subtract(this.launchPos);
        double d = rel.dot(axis);
        if (d <= 0) return 0;
        double tan = Math.tan(Math.toRadians(Math.max(this.scatter, 1f)));
        double radius = 0.5 + d * tan;
        double discArea = Math.PI * radius * radius;
        Vec3 u = axis.cross(new Vec3(0, 1, 0));
        if (u.lengthSqr() < 1.0E-4) u = axis.cross(new Vec3(1, 0, 0));
        u = vecCalc.getUnitizedVec3(u);
        Vec3 v = vecCalc.getUnitizedVec3(axis.cross(u));
        AABB box = entity.getBoundingBox();
        double minU = Double.MAX_VALUE, maxU = -Double.MAX_VALUE, minV = Double.MAX_VALUE, maxV = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            Vec3 corner = new Vec3((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ);
            Vec3 rel2 = corner.subtract(this.launchPos);
            Vec3 projected = rel2.subtract(axis.scale(rel2.dot(axis)));
            double pu = projected.dot(u);
            double pv = projected.dot(v);
            minU = Math.min(minU, pu);
            maxU = Math.max(maxU, pu);
            minV = Math.min(minV, pv);
            maxV = Math.max(maxV, pv);
        }
        double rectArea = Math.max(0, maxU - minU) * Math.max(0, maxV - minV);
        return Mth.clamp(rectArea / discArea, 0, 1);
    }
}
