package com.c2h6s.etshtinker.network.packet;

import com.c2h6s.etshtinker.network.handler.packetHandler;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicMainModuleItem;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.function.Supplier;


public class CycleIonizedCannonModulePacket {
    public CycleIonizedCannonModulePacket() {
    }

    public CycleIonizedCannonModulePacket(FriendlyByteBuf buf) {
    }

    public static void encode(CycleIonizedCannonModulePacket packet, FriendlyByteBuf buf) {
    }

    public static void handle(CycleIonizedCannonModulePacket packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> {
            ServerPlayer player = supplier.get().getSender();
            if (player == null) return;
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof IonizedCannon)) return;
            ToolStack tool = ToolStack.from(stack);
            IonizedCannon.getModuleInventory(stack).ifPresent(inventory -> {
                int currentIndex = tool.getPersistentData().getInt(IonizedCannon.KEY_CURRENT_MODULE);
                for (int i = 1; i < 27; i++) {
                    int index = (currentIndex + i) % 27;
                    var slot = inventory.getSlot(index);
                    if (slot.moduleItem instanceof BasicMainModuleItem) {
                        if (player.isUsingItem())
                            player.stopUsingItem();
                        tool.getPersistentData().putInt(IonizedCannon.KEY_CURRENT_MODULE, index);
                        packetHandler.sendToPlayer(new IonizedCannonModuleSync(index), player);
                        break;
                    }
                }
            });
        });
        supplier.get().setPacketHandled(true);
    }
}
