package com.c2h6s.etshtinker.network.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class IonizedCannonCooldownSync {
    private final ResourceLocation itemId;
    private final int startTime;
    private final int endTime;

    public IonizedCannonCooldownSync(ResourceLocation itemId, int startTime, int endTime) {
        this.itemId = itemId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public IonizedCannonCooldownSync(FriendlyByteBuf buf) {
        this.itemId = buf.readResourceLocation();
        this.startTime = buf.readVarInt();
        this.endTime = buf.readVarInt();
    }

    public static void encode(IonizedCannonCooldownSync packet, FriendlyByteBuf buf) {
        buf.writeResourceLocation(packet.itemId);
        buf.writeVarInt(packet.startTime);
        buf.writeVarInt(packet.endTime);
    }

    public static void handle(IonizedCannonCooldownSync packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;
            Item item = ForgeRegistries.ITEMS.getValue(packet.itemId);
            if (item == null || item == Items.AIR) return;
            minecraft.player.getCooldowns().cooldowns.put(item, new ItemCooldowns.CooldownInstance(packet.startTime, packet.endTime));
        });
        supplier.get().setPacketHandled(true);
    }
}
