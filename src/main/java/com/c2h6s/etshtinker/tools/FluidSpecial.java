package com.c2h6s.etshtinker.tools;

import com.c2h6s.etshtinker.Entities.IonizedCannonProjectileEntity;
import com.c2h6s.etshtinker.util.C;
import com.hoshino.cti.content.elementalSystem.ElementalDamageSource;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.content.entityTicker.tickers.Fiery;
import com.hoshino.cti.content.environmentSystem.EDamageSource;
import com.hoshino.cti.content.environmentSystem.EnvironmentalHandler;
import com.hoshino.cti.register.CtiAttributes;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.util.EntityInRangeUtil;
import com.hoshino.cti.util.EntityUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import java.util.List;
import java.util.UUID;

public abstract class FluidSpecial {
    public final String id;

    protected FluidSpecial(String id) {
        this.id = id;
    }
    public abstract @NotNull List<Component> getTooltips();
    public abstract @NotNull Component getDisplayName();
    public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity){};
    public void onProjectileTick(Player player, IToolStackView tool, IonizedCannonProjectileEntity entity, int tickCount){};
    public void onProjectileLaunch(Player player, IToolStackView tool, IonizedCannonProjectileEntity entity){};

    public static final FluidSpecial ELEMENTAL = new FluidSpecial("elemental") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("额外造成10%的火焰、冰霜、雷电和物理伤害"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("元素怒焰").withStyle(ChatFormatting.LIGHT_PURPLE);
        }
        @Override
        public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity) {
            target.invulnerableTime = 0;
            target.hurt(ElementalDamageSource.fiery(player),0.1f*damage);
            target.invulnerableTime = 0;
            target.hurt(ElementalDamageSource.frozen(player),0.1f*damage);
            target.invulnerableTime = 0;
            target.hurt(ElementalDamageSource.lightning(player),0.1f*damage);
            target.invulnerableTime = 0;
            target.hurt(DamageSource.playerAttack(player).bypassArmor(),0.1f*damage);
            target.invulnerableTime = 0;
        }
    };
    public static final FluidSpecial EXPLOSION = new FluidSpecial("explosion") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("第一次命中目标时，额外造成50%的范围爆炸伤害"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("爆炸").withStyle(ChatFormatting.GOLD);
        }
        @Override
        public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity) {
            if (firstAttack){
                float radius = 3f*entity.getScale();
                var level = player.level;
                level.getEntitiesOfClass(LivingEntity.class,
                        new AABB(target.position().subtract(radius,radius,radius),target.position().add(radius,radius,radius)), entity::canHitEntity).forEach(living -> {
                    var iT = living.invulnerableTime;
                    living.invulnerableTime = 0;
                    living.hurt(DamageSource.explosion(player), damage * 0.5f);
                    living.invulnerableTime = iT;
                });
                target.level.playSound(null,target, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS,1,1);
                if (player.level instanceof ServerLevel serverLevel)
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION,target.getX(),target.getY()+0.5f*target.getBbHeight(),target.getZ(),1,0,0,0,0);
            }
        }
    };
    public static final FluidSpecial FIERY = new FluidSpecial("fiery") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("对目标叠加5%最大灼伤叠加的灼伤层数并触发一次灼伤伤害"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("炽火").withStyle(style -> style.withColor(0xFF6900));
        }
        @Override
        public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity) {
            if (player.getAttributeValue(CtiAttributes.BURNT_INFLICT.get())>20){
                EntityUtil.inflictBurnt(player,target,tool, (float) (player.getAttributeValue(CtiAttributes.BURNT_INFLICT.get())*0.05f));
                var fiery = EntityTickerManager.getInstancePlayerSpecific(target,player.getUUID()).getTicker(CtiEntityTickers.FIERY.get());
                if (fiery!=null)
                    Fiery.burntDamage(target,player,fiery.level);
            }
        }
    };
    public static final FluidSpecial CORROSIVE = new FluidSpecial("corrosive") {
        public static final UUID CORROSIVE_UUID = UUID.fromString("742d09b3-ef41-31cd-e6be-90c72f96f385");
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("永久削减目标5%的护甲值"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("腐蚀").withStyle(style -> style.withColor(0xC9FF20));
        }
        @Override
        public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity) {
            var instance = target.getAttributes().getInstance(Attributes.ARMOR);
            if (instance!=null){
                double value = 0;
                var modifier = instance.getModifier(CORROSIVE_UUID);
                if (modifier!=null) {
                    value += modifier.getAmount();
                    instance.removeModifier(CORROSIVE_UUID);
                }
                value-=0.05f;
                value = Math.max(-1,value);
                instance.addTransientModifier(new AttributeModifier(CORROSIVE_UUID,"corrosive_armor_decrease",value, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    };
    public static final FluidSpecial IONIZE = new FluidSpecial("ionize") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("额外造成10%电离伤害并叠加少量电离危害"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("电离").withStyle(ChatFormatting.AQUA);
        }
        @Override
        public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity) {
            target.invulnerableTime = 0;
            EnvironmentalHandler.hurtEntity(target,EDamageSource.indirectIonize(false, player,1),damage*0.1f);
            if (EnvironmentalHandler.getIonizeResistance(target) <= 1.5 &&EnvironmentalHandler.getIonizeValue(target) < 50) {
                EnvironmentalHandler.addIonizeValue(target, 4);
            }
        }
    };
    public static final FluidSpecial TRACKING = new FluidSpecial("tracking") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("自动瞄准射程范围内最近的目标开火"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("自瞄").withStyle(ChatFormatting.AQUA);
        }
        @Override
        public void onProjectileLaunch(Player player, IToolStackView tool, IonizedCannonProjectileEntity entity) {
            var target = EntityInRangeUtil.getNearestEntity(player,entity.getLength(),new IntOpenHashSet(),entity::canHitEntity);
            if (target!=null){
                entity.setDeltaMovement(target.position().subtract(player.position()).normalize());
            }
        }
    };
    public static final FluidSpecial MAGIC_DAMAGE = new FluidSpecial("magic_damage") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("额外造成25%穿魔的魔法伤害"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("魔法伤害").withStyle(ChatFormatting.LIGHT_PURPLE);
        }
        @Override
        public void applyAfterHit(Player player, IToolStackView tool, LivingEntity target, float damage, boolean firstAttack, IonizedCannonProjectileEntity entity) {
            target.invulnerableTime = 0;
            target.hurt(new EntityDamageSource(DamageSource.MAGIC.getMsgId(), player).bypassMagic().bypassArmor().setMagic().bypassEnchantments(),0.25f*damage);
        }
    };
    public static final FluidSpecial RANDOM_SCATTER = new FluidSpecial("random_scatter") {
        @Override
        public @NotNull List<Component> getTooltips() {
            return List.of(Component.literal("增大12°散射角"));
        }
        @Override
        public @NotNull Component getDisplayName() {
            return Component.literal("随机散射").withStyle(ChatFormatting.RED);
        }
        @Override
        public void onProjectileLaunch(Player player, IToolStackView tool, IonizedCannonProjectileEntity entity) {
            entity.scatter+=12;
        }
    };

}
