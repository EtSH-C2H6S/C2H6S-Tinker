package com.c2h6s.etshtinker.init;


import com.c2h6s.etshtinker.init.entityReg.etshtinkerBotEntity;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import com.c2h6s.etshtinker.client.render.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

import static com.c2h6s.etshtinker.etshtinker.MOD_ID;
import static com.c2h6s.etshtinker.util.modloaded.BOTloaded;


@EventBusSubscriber(modid = MOD_ID, value = {Dist.CLIENT}, bus = Bus.MOD)
public class etshtinkerEntityRenderers {
    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(etshtinkerEntity.novascikle.get(), renderScikle::new);
        event.registerEntityRenderer(etshtinkerEntity.exoslash.get(), GlowingThrownRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.shadowaxeentity.get(), renderNightSlash::new);
        event.registerEntityRenderer(etshtinkerEntity.lightningarrow.get(), lightningarrowRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.plasmawaveslashEntity.get(), renderSlash::new);
        event.registerEntityRenderer(etshtinkerEntity.plasmarrowEntity.get(), renderplasmarrow::new);
        event.registerEntityRenderer(etshtinkerEntity.plasmaexplosionentity.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.slashentity.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.phantomswordentity.get(), rendersword::new);
        event.registerEntityRenderer(etshtinkerEntity.annihilateexplosionentity.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.enchantedswordentity.get(), renderenchantsword::new);
        event.registerEntityRenderer(etshtinkerEntity.nights_slash_entity.get(), renderNightSlash::new);
        event.registerEntityRenderer(etshtinkerEntity.nights_slash_entity_b.get(), renderNightSlash::new);
        event.registerEntityRenderer(etshtinkerEntity.PLASMA_SLASH.get(), plasmaSlashRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.vibration_acceptor.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.sculk_sword.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.sonic_boom.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.shock_wave.get(), ShockWaveRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.exo_ligh.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.exo_orb.get(), GlowingThrownRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.poison_cloud.get(), NoopRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.EXO_SLASH.get(), ExoSlashRenderer::new);
        event.registerEntityRenderer(etshtinkerEntity.IONIZED_LASER.get(), RenderIonizedLaser::new);
        event.registerEntityRenderer(etshtinkerEntity.SCATTER_BLASTER.get(), NoopRenderer::new);
        if (BOTloaded){
            event.registerEntityRenderer(etshtinkerBotEntity.ALFBURST.get(), NoopRenderer::new);
        }
    }
}

