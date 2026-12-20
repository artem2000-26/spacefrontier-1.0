package com.spacefrontier.client;

import com.spacefrontier.ModEntities;
import com.spacefrontier.SpaceFrontier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class is only loaded on the client.
@Mod(value = SpaceFrontier.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SpaceFrontier.MODID, value = Dist.CLIENT)
public class SpaceFrontierClient {
    public SpaceFrontierClient(ModContainer container) {
        // Config screen: Mods > Space Frontier > Config
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SPACE_DEBRIS.get(), DebrisRenderer::new);
    }
}
