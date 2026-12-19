package com.c2h6s.etshtinker.client.event;

import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.network.packet.CycleIonizedCannonModulePacket;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import static com.c2h6s.etshtinker.etshtinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EtshKeyMappings {
    public static final KeyMapping CYCLE_MODULE = new KeyMapping("key.etshtinker.cycle_module", GLFW.GLFW_KEY_G, "key.categories.etshtinker"){
        @Override
        public void setDown(boolean p_90846_) {
            boolean alreadyDown = isDown();
            super.setDown(p_90846_);
            if (isDown()&&!alreadyDown){
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.player != null && minecraft.player.getMainHandItem().getItem() instanceof IonizedCannon) {
                    packetHandler.sendToServer(new CycleIonizedCannonModulePacket());
                }
            }
        }
    };

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(CYCLE_MODULE);
    }
}
