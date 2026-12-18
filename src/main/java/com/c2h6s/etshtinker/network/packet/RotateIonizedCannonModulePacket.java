package com.c2h6s.etshtinker.network.packet;

import com.c2h6s.etshtinker.menu.IonizedCannonModuleMenu;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RotateIonizedCannonModulePacket {
    public final int slotIndex;
    public RotateIonizedCannonModulePacket(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public static void encode(RotateIonizedCannonModulePacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.slotIndex);
    }

    public static RotateIonizedCannonModulePacket decode(FriendlyByteBuf buf) {
        return new RotateIonizedCannonModulePacket(buf.readVarInt());
    }

    public static void handle(RotateIonizedCannonModulePacket packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> {
            ServerPlayer player = supplier.get().getSender();
            if (player != null && player.containerMenu instanceof IonizedCannonModuleMenu menu) {
                if (packet.slotIndex >= 0 && packet.slotIndex < IonizedCannonModuleMenu.MODULE_SLOTS) {
                    IonizedCannon.getModuleInventory(menu.getHostStack()).ifPresent(inventory -> inventory.rotateSlot(packet.slotIndex));
                }
            }
        });
        supplier.get().setPacketHandled(true);
    }
}
