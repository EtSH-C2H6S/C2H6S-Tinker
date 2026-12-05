package com.c2h6s.etshtinker.Modifiers;

import com.c2h6s.etshtinker.Entities.plasmawaveslashentity;
import com.c2h6s.etshtinker.Modifiers.modifiers.EtshModifieriii;
import com.c2h6s.etshtinker.init.etshtinkerParticleType;
import com.hoshino.cti.Modifier.genre.elemental.fiery.ReplacedHeatSword;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import slimeknights.mantle.util.OffhandCooldownTracker;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.modifiers.ability.interaction.BlockingModifier;

import static com.c2h6s.etshtinker.init.etshtinkerEntity.*;
import static com.c2h6s.etshtinker.util.vecCalc.*;

public class plasmawaveslashmodifier extends EtshModifieriii implements GeneralInteractionModifierHook {
    protected void registerHooks(ModuleHookMap.Builder builder){
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.GENERAL_INTERACT);
    }
    public InteractionResult onToolUse(IToolStackView tool, ModifierEntry modfier, Player player, InteractionHand interactionHand, InteractionSource interactionSource) {
        if (interactionHand == InteractionHand.MAIN_HAND){
            GeneralInteractionModifierHook.startUsingWithDrawtime(tool,modfier.getId(),player,InteractionHand.MAIN_HAND,0.5f);
            return InteractionResult.CONSUME;
        }
        else return InteractionResult.PASS;
    }
    public int getUseDuration(IToolStackView tool, ModifierEntry modifier) {
        return 72000;
    }

    @Override
    public void onUsingTick(IToolStackView tool, ModifierEntry modifier, LivingEntity entity, int timeLeft) {
        if (entity instanceof ServerPlayer player&&72000-timeLeft==(int)(20/ReplacedHeatSword.getOverHeatAttackSpeed(player))){
            player.getLevel().sendParticles(etshtinkerParticleType.electric.get(), player.getX(), player.getY() + 0.5 * player.getBbHeight(), player.getZ(), 20, 1, 1, 1, 0.15);
        }
    }

    public void onStoppedUsing(IToolStackView tool, ModifierEntry modifier, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player){
            float amplifier = Math.min(1.25F,(float) (72000-timeLeft)/(20/ReplacedHeatSword.getOverHeatAttackSpeed(player)));
            if (amplifier>=1) {
                this.createslash(player, amplifier, tool);
                OffhandCooldownTracker.swingHand(player, InteractionHand.MAIN_HAND, false);
            }
        }
    }
    public UseAnim getUseAction(IToolStackView tool, ModifierEntry modifier) {
        return BlockingModifier.blockWhileCharging(tool,UseAnim.SPEAR);
    }
    public void createslash(Player player, float amplifier, IToolStackView tool){
        if (player != null){
            Level world =player.level;
            player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1,1.25f);
            plasmawaveslashentity slash =new plasmawaveslashentity(plasmawaveslashEntity.get(),world);
            slash.notExtra = true;
            slash.amplifier = amplifier;
            world.noCollision(slash);
            slash.noCulling=true;
            slash.setOwner(player);
            slash.setPos(player.getX(),player.getY()+0.5*player.getBbHeight(),player.getZ());
            slash.tool=tool;
            Vec3 vec3 =getUnitizedVec3(player.getLookAngle());
            slash.setDeltaMovement(vec3.scale(5));
            slash.lerpMotion(vec3.x*5,vec3.y*5,vec3.z*5);
            world.addFreshEntity(slash);
        }
    }
}
