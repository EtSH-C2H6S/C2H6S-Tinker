package com.c2h6s.etshtinker.Entities;

import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.init.etshtinkerEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.c2h6s.etshtinker.util.vecCalc.getMold;

public class NightSlashEntityB extends ItemProjectile{
    public int time =0;
    public float damage =0;
    public int hittimes=0;
    public static final UUID NS_ARMOR_UUID = UUID.fromString("e41234f2-7d29-8f21-635b-91f34ea78b60");

    public NightSlashEntityB(EntityType<? extends ItemProjectile> p_37248_, Level p_37249_) {
        super(p_37248_, p_37249_);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void tick() {
        Level world = this.level;
        Player player =this.getOwner() instanceof Player e ? e:null;
        time++;
        Vec3 movement =this.getDeltaMovement();
        this.setPos(movement.x+this.getX(),movement.y+this.getY(),movement.z+this.getZ());
        double angle =((this.tickCount * 100 % 360)*Math.PI)/180;
        Vec3 anglevec =new Vec3(Math.sin(angle),0,Math.cos(angle)).scale(2);
        if (getMold(movement)<=2){
            this.setDeltaMovement(movement.scale(1.15));
        }
        if (this.tickCount%2==0) {
            AABB aabb = new AABB(this.getX() + anglevec.x, this.getY(), this.getZ() + anglevec.z, this.getX(), this.getY(), this.getZ()).inflate(2.25);
            List<LivingEntity> ls = world.getEntitiesOfClass(LivingEntity.class, aabb);
            if (!ls.isEmpty()) {
                for (LivingEntity targets : ls) {
                    if (targets != null && player != null && targets != this.getOwner() && !(targets instanceof Player)) {
                        targets.invulnerableTime = 0;
                        targets.hurt(DamageSource.playerAttack(player), this.damage);
                        targets.invulnerableTime = 0;
                        AttributeInstance instance = targets.getAttributes().getInstance(Attributes.ARMOR);
                        AttributeInstance instance1 = targets.getAttributes().getInstance(Attributes.ARMOR_TOUGHNESS);
                        var originalVal = 0d;
                        if (instance1 != null) {
                            if (instance1.getModifier(NS_ARMOR_UUID)!=null){
                                originalVal = instance1.getModifier(NS_ARMOR_UUID).getAmount();
                                instance1.removeModifier(NS_ARMOR_UUID);
                            }
                            instance1.addTransientModifier(new AttributeModifier(NS_ARMOR_UUID,"cti.armor_reduce",Math.max(originalVal-0.01f,0), AttributeModifier.Operation.MULTIPLY_TOTAL));
                            originalVal = 0;
                        }
                        if (instance != null) {
                            if (instance.getModifier(NS_ARMOR_UUID)!=null){
                                originalVal = instance.getModifier(NS_ARMOR_UUID).getAmount();
                                instance.removeModifier(NS_ARMOR_UUID);
                            }
                            instance.addTransientModifier(new AttributeModifier(NS_ARMOR_UUID,"cti.armor_reduce",Math.max(originalVal-0.01f,0), AttributeModifier.Operation.MULTIPLY_TOTAL));
                        }
                        targets.invulnerableTime = 0;
                        targets.hurt(DamageSource.playerAttack(player).bypassArmor(), this.damage * 0.5F);
                        targets.invulnerableTime = 0;
                        targets.hurt(DamageSource.explosion(player), this.damage * 0.5F);
                        hittimes++;
                    }
                }
            }
        }
        if (this.time>200){
            this.discard();
        }
        if (this.hittimes>15){
            this.discard();
        }
        super.tick();
    }

    @Override
    protected Item getDefaultItem() {
        return null;
    }

    @Override
    protected void defineSynchedData() {
        this.getEntityData().define(this.DATA_ITEM_STACK, new ItemStack(etshtinkerItems.night_slash_b.get()));
    }
    @Override
    public ItemStack getItem() {
        return new ItemStack(etshtinkerItems.night_slash_b.get());
    }
}
