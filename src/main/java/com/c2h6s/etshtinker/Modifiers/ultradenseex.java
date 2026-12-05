package com.c2h6s.etshtinker.Modifiers;

import com.c2h6s.etshtinker.Modifiers.modifiers.EtshModifieriii;
import com.c2h6s.etshtinker.etshtinker;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;


public class ultradenseex extends EtshModifieriii {
    public static final ResourceLocation UDE_LOCATION = etshtinker.getResourceLoc("ultradenseex");

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }

    @Override
    public float onGetMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        float boostedDamage = damage;
        float percentage = Math.min(0.75f,0.15f*modifier.getLevel());
        if (!tool.getPersistentData().getBoolean(UDE_LOCATION)) {
            tool.getPersistentData().putBoolean(UDE_LOCATION, true);
            for (ModifierEntry entry : tool.getModifierList()) {
                if (entry.getModifier() != modifier.getModifier()) {
                    boostedDamage = entry.getHook(ModifierHooks.MELEE_DAMAGE).getMeleeDamage(tool, modifier, context, damage, boostedDamage);
                }
            }
        }
        tool.getPersistentData().putBoolean(UDE_LOCATION, false);

        return damage*(1-percentage)+boostedDamage*percentage;
    }
}
