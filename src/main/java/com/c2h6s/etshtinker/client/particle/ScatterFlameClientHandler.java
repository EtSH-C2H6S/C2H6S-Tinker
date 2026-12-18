package com.c2h6s.etshtinker.client.particle;

import com.c2h6s.etshtinker.network.packet.ScatterFlamePacket;
import com.c2h6s.etshtinker.util.vecCalc;
import com.hoshino.cti.client.CtiParticleType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

public class ScatterFlameClientHandler {
    public static void handleParticle(ScatterFlamePacket packet) {
        Vec3 direction = vecCalc.getUnitizedVec3(new Vec3(packet.dx, packet.dy, packet.dz));
        if (direction.lengthSqr() <= 0) return;
        double tan = Math.tan(Math.toRadians(packet.scatter)*2);
        for (int i = 0; i < 16; i++) {
            Vec3 scattered = vecCalc.getScatteredVec3(direction, tan);
            Minecraft.getInstance().level.addParticle(CtiParticleType.RED_SPARK.get(), packet.x, packet.y, packet.z,
                    scattered.x * packet.speed, scattered.y * packet.speed, scattered.z * packet.speed);
        }
    }
}
