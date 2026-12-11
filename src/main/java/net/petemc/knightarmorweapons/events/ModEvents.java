package net.petemc.knightarmorweapons.events;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.petemc.knightarmorweapons.KnightArmorWeapons;
import net.petemc.knightarmorweapons.client.KnightArmorClientExtensions;
import net.petemc.knightarmorweapons.client.renderer.ThrowableAxeRenderer;
import net.petemc.knightarmorweapons.entity.ModEntities;
import net.petemc.knightarmorweapons.entity.ThrowableAxeEntity;
import net.petemc.knightarmorweapons.items.ModItems;

/** Client mod-bus events. The flat inventory icons need no code: the item model definitions (assets/.../items/*.json) pick the "_gui" model. */
@EventBusSubscriber(modid = KnightArmorWeapons.MOD_ID, value = Dist.CLIENT)
public class ModEvents {
    // Since 26.4 entity renderers live in a client registry keyed by the entity type id
    @SubscribeEvent
    public static void registerEntityRenderers(RegisterEvent event) {
        EntityRendererProvider<ThrowableAxeEntity> axeRenderer = ThrowableAxeRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, ModEntities.THROWABLE_AXE.getId(), () -> axeRenderer);
    }

    // Fired on every resource reload after the model layers were baked
    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        KnightArmorClientExtensions.bakeModels(event.getEntityModels());
    }

    // The 3D armor model and texture for all four Knight armor pieces
    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(KnightArmorClientExtensions.INSTANCE,
                ModItems.KNIGHT_HELMET.get(), ModItems.KNIGHT_CHESTPLATE.get(), ModItems.KNIGHT_LEGGINGS.get(), ModItems.KNIGHT_BOOTS.get());
    }
}
