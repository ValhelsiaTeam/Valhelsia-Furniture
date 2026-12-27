package net.valhelsia.valhelsia_furniture.datagen.tags

import net.minecraft.tags.BlockItemTagId
import net.valhelsia.dataforge.tag.DataForgeBlockItemTagsProvider
import net.valhelsia.valhelsia_furniture.core.registry.ModBlocks
import net.valhelsia.valhelsia_furniture.core.registry.ModTags

class ModBlockItemTagsProvider(
    tagSupplier: (BlockItemTagId) -> CombinedAppender
) : DataForgeBlockItemTagsProvider(tagSupplier) {

    override fun run() {
        tag(ModTags.BlockItems.OAK_DESKS).add(ModBlocks.OAK_DESK.get(), ModBlocks.OAK_DESK_DRAWER.get())
        tag(ModTags.BlockItems.SPRUCE_DESKS).add(ModBlocks.SPRUCE_DESK.get(), ModBlocks.SPRUCE_DESK_DRAWER.get())
        tag(ModTags.BlockItems.BIRCH_DESKS).add(ModBlocks.BIRCH_DESK.get(), ModBlocks.BIRCH_DESK_DRAWER.get())
        tag(ModTags.BlockItems.JUNGLE_DESKS).add(ModBlocks.JUNGLE_DESK.get(), ModBlocks.JUNGLE_DESK_DRAWER.get())
        tag(ModTags.BlockItems.ACACIA_DESKS).add(ModBlocks.ACACIA_DESK.get(), ModBlocks.ACACIA_DESK_DRAWER.get())
        tag(ModTags.BlockItems.CHERRY_DESKS).add(ModBlocks.CHERRY_DESK.get(), ModBlocks.CHERRY_DESK_DRAWER.get())
        tag(ModTags.BlockItems.DARK_OAK_DESKS).add(ModBlocks.DARK_OAK_DESK.get(), ModBlocks.DARK_OAK_DESK_DRAWER.get())
        tag(ModTags.BlockItems.MANGROVE_DESKS).add(ModBlocks.MANGROVE_DESK.get(), ModBlocks.MANGROVE_DESK_DRAWER.get())
        tag(ModTags.BlockItems.CRIMSON_DESKS).add(ModBlocks.CRIMSON_DESK.get(), ModBlocks.CRIMSON_DESK_DRAWER.get())
        tag(ModTags.BlockItems.WARPED_DESKS).add(ModBlocks.WARPED_DESK.get(), ModBlocks.WARPED_DESK_DRAWER.get())
        tag(ModTags.BlockItems.DESKS).addTag(
            ModTags.BlockItems.OAK_DESKS,
            ModTags.BlockItems.SPRUCE_DESKS,
            ModTags.BlockItems.BIRCH_DESKS,
            ModTags.BlockItems.JUNGLE_DESKS,
            ModTags.BlockItems.ACACIA_DESKS,
            ModTags.BlockItems.CHERRY_DESKS,
            ModTags.BlockItems.DARK_OAK_DESKS,
            ModTags.BlockItems.MANGROVE_DESKS,
            ModTags.BlockItems.CRIMSON_DESKS,
            ModTags.BlockItems.WARPED_DESKS
        )
        tag(ModTags.BlockItems.FABRIC_DESK_LAMPS).add(*ModBlocks.FABRIC_DESK_LAMPS.values().map { it.get() }.toTypedArray())
    }
}