package net.valhelsia.valhelsia_furniture;

import net.minecraft.resources.Identifier;
import net.valhelsia.valhelsia_core.core.ModDefinition;
import net.valhelsia.valhelsia_furniture.client.ModClientRegistryCollector;
import net.valhelsia.valhelsia_furniture.core.registry.ModRegistryCollector;

public class ValhelsiaFurniture {

    public static final String MOD_ID = "valhelsia_furniture";

    public static final ModDefinition MOD = ModDefinition.of(MOD_ID);

    public static void init() {
        MOD.configure()
                .addRegistryCollector(ModRegistryCollector::new)
                .addClientRegistryCollector(() -> ModClientRegistryCollector::new)
                .register();
    }

    public static Identifier location(String path) {
        return Identifier.fromNamespaceAndPath(ValhelsiaFurniture.MOD_ID, path);
    }
}