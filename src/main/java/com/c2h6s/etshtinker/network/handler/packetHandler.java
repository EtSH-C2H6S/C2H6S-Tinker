package com.c2h6s.etshtinker.network.handler;

import com.c2h6s.etshtinker.network.packet.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import static com.c2h6s.etshtinker.etshtinker.MOD_ID;

public class packetHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(new ResourceLocation(MOD_ID, "tinker_packet"), () -> "1", "1"::equals, "1"::equals);
    static int id = 0;

    public static void init() {
        INSTANCE.registerMessage(id++, warpattackPacket.class, warpattackPacket::encode, warpattackPacket::decode, warpattackPacket::handle);
        INSTANCE.registerMessage(id++, exoslashPacket.class, exoslashPacket::encode, exoslashPacket::decode, exoslashPacket::handle);
        INSTANCE.registerMessage(id++, alfbeamPacket.class, alfbeamPacket::encode, alfbeamPacket::decode, alfbeamPacket::handle);
        INSTANCE.registerMessage(id++, nightslashPacket.class, nightslashPacket::encode, nightslashPacket::decode, nightslashPacket::handle);
        INSTANCE.registerMessage(id++, plasmaSlashPacket.class, plasmaSlashPacket::encode, plasmaSlashPacket::decode, plasmaSlashPacket::handle);
        INSTANCE.registerMessage(id++, FluidChamberSync.class, FluidChamberSync::encode, FluidChamberSync::decode, FluidChamberSync::handle);
        INSTANCE.messageBuilder(FluidChamberSync.class,id++, NetworkDirection.PLAY_TO_CLIENT).decoder(FluidChamberSync::new).encoder(FluidChamberSync::encode).consumerMainThread(FluidChamberSync::handle).add();
        INSTANCE.messageBuilder(IonizedCannonChargeSync.class,id++, NetworkDirection.PLAY_TO_CLIENT).decoder(IonizedCannonChargeSync::new).encoder(IonizedCannonChargeSync::encode).consumerMainThread(IonizedCannonChargeSync::handle).add();
        INSTANCE.messageBuilder(ScatterFlamePacket.class,id++, NetworkDirection.PLAY_TO_CLIENT).decoder(ScatterFlamePacket::new).encoder(ScatterFlamePacket::encode).consumerMainThread(ScatterFlamePacket::handle).add();
        INSTANCE.messageBuilder(RotateIonizedCannonModulePacket.class,id++, NetworkDirection.PLAY_TO_SERVER).decoder(RotateIonizedCannonModulePacket::decode).encoder(RotateIonizedCannonModulePacket::encode).consumerMainThread(RotateIonizedCannonModulePacket::handle).add();
        INSTANCE.messageBuilder(CycleIonizedCannonModulePacket.class,id++, NetworkDirection.PLAY_TO_SERVER).decoder(CycleIonizedCannonModulePacket::new).encoder(CycleIonizedCannonModulePacket::encode).consumerMainThread(CycleIonizedCannonModulePacket::handle).add();
        INSTANCE.messageBuilder(IonizedCannonModuleSync.class,id++, NetworkDirection.PLAY_TO_CLIENT).decoder(IonizedCannonModuleSync::new).encoder(IonizedCannonModuleSync::encode).consumerMainThread(IonizedCannonModuleSync::handle).add();
        INSTANCE.messageBuilder(IonizedCannonCooldownSync.class,id++, NetworkDirection.PLAY_TO_CLIENT).decoder(IonizedCannonCooldownSync::new).encoder(IonizedCannonCooldownSync::encode).consumerMainThread(IonizedCannonCooldownSync::handle).add();
    }

    public static <MSG> void sendToServer(MSG msg){
        INSTANCE.sendToServer(msg);
    }

    public static <MSG> void sendToPlayer(MSG msg, ServerPlayer player){
        INSTANCE.send(PacketDistributor.PLAYER.with(()->player),msg);
    }
}

