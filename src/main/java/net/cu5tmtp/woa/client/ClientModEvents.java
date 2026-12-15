package net.cu5tmtp.woa.client;

import net.cu5tmtp.woa.WandOfAwakening;
import net.cu5tmtp.woa.client.model.AnimatedBlockModel;
import net.cu5tmtp.woa.client.renderer.AnimatedBlockRenderer;
import net.cu5tmtp.woa.registry.WoaEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WandOfAwakening.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(WoaEntities.ANIMATED_BLOCK.get(), AnimatedBlockRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AnimatedBlockRenderer.ANIMATED_BLOCK_LAYER, AnimatedBlockModel::createBodyLayer);
    }
}
