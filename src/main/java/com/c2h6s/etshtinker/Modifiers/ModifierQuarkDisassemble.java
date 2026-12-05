package com.c2h6s.etshtinker.Modifiers;

import com.c2h6s.etshtinker.Entities.damageSources.playerThroughSource;
import com.c2h6s.etshtinker.Modifiers.modifiers.EtshModifieriii;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.register.CtiEntityTickers;
import com.hoshino.cti.util.CommonUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class ModifierQuarkDisassemble extends EtshModifieriii {
    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage, float baseKnockback, float knockback) {
        LivingEntity target =context.getLivingTarget();
        if (target!=null&&!(target instanceof Player)&&context.isFullyCharged()){
            target.invulnerableTime=0;
            if (context.getAttacker() instanceof Player player) {
                playerThroughSource.PlayerQuark(player, damage*0.1f).hurtEntity(target);
                EntityTickerManager.getInstancePlayerSpecific(target,player.getUUID()).addTicker(
                        new EntityTickerInstance(CtiEntityTickers.ATOMIC_DECOMPOSE.get(), modifier.getLevel()*10,200),Integer::sum,Integer::max
                );
            }
            target.getPersistentData().putInt("quark_disassemble",target.getPersistentData().getInt("quark_disassemble")+30*modifier.getLevel()+80);
        }
        return knockback;
    }

    @Override
    public boolean modifierOnProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (attacker instanceof Player player && target!=null&&!(target instanceof Player)&&projectile instanceof AbstractArrow arrow&&arrow.isCritArrow()){
            target.getPersistentData().putInt("quark_disassemble",target.getPersistentData().getInt("quark_disassemble")+30*modifier.getLevel()+80);
            EntityTickerManager.getInstancePlayerSpecific(target,player.getUUID()).addTicker(
                    new EntityTickerInstance(CtiEntityTickers.ATOMIC_DECOMPOSE.get(), modifier.getLevel()*10,200),Integer::sum,Integer::max
            );
        }
        return false;
    }
}
