package com.c2h6s.etshtinker.client.event;

import com.c2h6s.etshtinker.init.ItemReg.etshtinkerItems;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModule;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonMainModuleItem;
import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.network.packet.CycleIonizedCannonModulePacket;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import static com.c2h6s.etshtinker.etshtinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID,bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class EtshClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase== TickEvent.Phase.START){
            var mc = Minecraft.getInstance();
            if (mc.player!=null&&mc.player.getMainHandItem().is(etshtinkerItems.IONIZED_CANNON.get())){
                var stack = mc.player.getMainHandItem();
                IonizedCannon.getModuleInventory(stack).ifPresent(inventory -> {
                    var tool = ToolStack.from(stack);
                    var slot = inventory.getSlot(tool.getPersistentData().getInt(IonizedCannon.KEY_CURRENT_MODULE));
                    if (mc.options.keyUse.isDown()&&!slot.isEmpty()&&slot.moduleItem instanceof IIonizedCannonMainModuleItem mainModuleItem&&!mainModuleItem.getMainModule().needCharging(tool,inventory,slot))
                        mc.startUseItem();
                });
            }
        }
    }
}
