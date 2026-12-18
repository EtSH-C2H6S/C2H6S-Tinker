package com.c2h6s.etshtinker.network.packet;

import com.c2h6s.etshtinker.client.particle.ScatterFlameClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ScatterFlamePacket {
    public final double x;
    public final double y;
    public final double z;
    public final float dx;
    public final float dy;
    public final float dz;
    public final float speed;
    public final float scatter;

    public ScatterFlamePacket(Vec3 pos, Vec3 direction, float speed, float scatter) {
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;
        this.dx = (float) direction.x;
        this.dy = (float) direction.y;
        this.dz = (float) direction.z;
        this.speed = speed;
        this.scatter = scatter;
    }

    public ScatterFlamePacket(FriendlyByteBuf buf) {
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.dx = buf.readFloat();
        this.dy = buf.readFloat();
        this.dz = buf.readFloat();
        this.speed = buf.readFloat();
        this.scatter = buf.readFloat();
    }

    public static void encode(ScatterFlamePacket packet, FriendlyByteBuf buf) {
        buf.writeDouble(packet.x);
        buf.writeDouble(packet.y);
        buf.writeDouble(packet.z);
        buf.writeFloat(packet.dx);
        buf.writeFloat(packet.dy);
        buf.writeFloat(packet.dz);
        buf.writeFloat(packet.speed);
        buf.writeFloat(packet.scatter);
    }

    public static void handle(ScatterFlamePacket packet, Supplier<NetworkEvent.Context> supplier) {
        if (supplier.get().getDirection().getReceptionSide().isClient()) {
            supplier.get().enqueueWork(() -> {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ScatterFlameClientHandler.handleParticle(packet));
            });
        }
        supplier.get().setPacketHandled(true);
    }
}
