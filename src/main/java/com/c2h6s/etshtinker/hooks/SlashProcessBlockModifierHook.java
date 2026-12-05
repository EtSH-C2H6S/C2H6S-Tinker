package com.c2h6s.etshtinker.hooks;

import com.c2h6s.etshtinker.Entities.PlasmaSlashEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Collection;

public interface SlashProcessBlockModifierHook {
    default void processBlockClicked(ToolStack tool, Player player, PlasmaSlashEntity slash, boolean isCritical, float slashDamage, BlockPos pos, BlockState state){
    }
    record AllMerger(Collection<SlashProcessBlockModifierHook> modules) implements SlashProcessBlockModifierHook{
        @Override
        public void processBlockClicked(ToolStack tool, Player player, PlasmaSlashEntity slash, boolean isCritical, float slashDamage, BlockPos pos, BlockState state) {
            for (SlashProcessBlockModifierHook module:this.modules){
                module.processBlockClicked(tool,player,slash,isCritical,slashDamage,pos,state);
            }
        }
    }
}
