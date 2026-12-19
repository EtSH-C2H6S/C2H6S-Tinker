package com.c2h6s.etshtinker.network.packet;

import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.function.Supplier;

public class IonizedCannonModuleSync {
    private final int moduleIndex;

    public IonizedCannonModuleSync(int moduleIndex) {
        this.moduleIndex = moduleIndex;
    }

    public IonizedCannonModuleSync(FriendlyByteBuf buf) {
        this.moduleIndex = buf.readVarInt();
    }

    public static void encode(IonizedCannonModuleSync packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.moduleIndex);
    }

    public static void handle(IonizedCannonModuleSync packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;
            ItemStack stack = minecraft.player.getMainHandItem();
            if (!(stack.getItem() instanceof IonizedCannon)) return;
            ToolStack.from(stack).getPersistentData().putInt(IonizedCannon.KEY_CURRENT_MODULE, packet.moduleIndex);
        });
        supplier.get().setPacketHandled(true);
    }
}
