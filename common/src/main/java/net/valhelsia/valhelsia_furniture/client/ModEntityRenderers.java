package net.valhelsia.valhelsia_furniture.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.valhelsia.valhelsia_core.api.client.registry.helper.EntityRendererRegistryHelper;
import net.valhelsia.valhelsia_furniture.ValhelsiaFurniture;
import net.valhelsia.valhelsia_furniture.common.entity.SeatEntity;
import net.valhelsia.valhelsia_furniture.core.registry.ModEntities;

import java.util.function.Supplier;

public class ModEntityRenderers {

    public static final EntityRendererRegistryHelper HELPER = ValhelsiaFurniture.MOD.getClientRegistryManager().getHelper(ClientRegistries.ENTITY_RENDERER);

    public static final Supplier<EntityRendererProvider<SeatEntity>> SEAT = HELPER.register(ModEntities.SEAT, NoopRenderer::new);
}
