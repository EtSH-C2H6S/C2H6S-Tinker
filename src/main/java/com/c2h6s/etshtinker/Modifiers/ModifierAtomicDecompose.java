package com.c2h6s.etshtinker.Modifiers;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtshModifieriii;
import com.hoshino.cti.api.interfaces.IModifierWithSpecialDesc;
import com.hoshino.cti.content.entityTicker.EntityTickerInstance;
import com.hoshino.cti.content.entityTicker.EntityTickerManager;
import com.hoshino.cti.register.CtiEntityTickers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

import java.util.List;

public class ModifierAtomicDecompose extends EtshModifieriii implements IModifierWithSpecialDesc {
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity target =context.getLivingTarget();
        if (target!=null&&context.isFullyCharged()&&!(target instanceof Player)&&context.getAttacker() instanceof Player player){
            EntityTickerManager.getInstancePlayerSpecific(target,player.getUUID()).addTicker(
                    new EntityTickerInstance(CtiEntityTickers.ATOMIC_DECOMPOSE.get(),(context.isCritical()?2:1) * modifier.getLevel(),200),Integer::sum,Integer::max
            );
        }
    }

    @Override
    public boolean modifierOnProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (attacker instanceof Player player && target!=null&&!(target instanceof Player)&&RANDOM.nextFloat()<0.25f){
            EntityTickerManager.getInstancePlayerSpecific(target,player.getUUID()).addTicker(
                    new EntityTickerInstance(CtiEntityTickers.ATOMIC_DECOMPOSE.get(), modifier.getLevel(),200),Integer::sum,Integer::max
            );
        }
        return false;
    }

    @Override
    public List<String> getDesc() {
        return List.of("info.cti.chaotic_damage");
    }
}
