package net.valhelsia.valhelsia_furniture.datagen.models;

import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.resources.Identifier;
import net.valhelsia.valhelsia_furniture.ValhelsiaFurniture;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author Valhelsia Team - stal111
 * @since 2023-06-12
 */
public class ModModelTemplates {

    public static final Map<String, ModelTemplate> TABLE_TEMPLATES = Stream.of(
            "", "_n", "_e", "_s", "_w", "_ne", "_nes", "_nesw",
            "_new", "_ns", "_nsw", "_nw", "_sw", "_es", "_esw", "_ew"
    ).collect(Collectors.toUnmodifiableMap(
            Function.identity(),
            suffix -> create("template_table" + suffix, ModTextureSlots.TABLE, ModTextureSlots.CONNECTED_TABLE)
    ));
    public static final ModelTemplate CHAIR = create("template_chair", ModTextureSlots.CHAIR);
    public static final ModelTemplate UPHOLSTERED_CHAIR = create("template_upholstered_chair", ModTextureSlots.WOOL, ModTextureSlots.WOOD);
    public static final ModelTemplate STOOL = create("template_stool", ModTextureSlots.STOOL);
    public static final ModelTemplate STOOL_ROTATED = create("template_stool_rotated", ModTextureSlots.STOOL);
    public static final ModelTemplate UPHOLSTERED_STOOL = create("template_upholstered_stool", ModTextureSlots.WOOD, ModTextureSlots.WOOL);
    public static final ModelTemplate UPHOLSTERED_STOOL_ROTATED = create("template_upholstered_stool_rotated", ModTextureSlots.WOOD, ModTextureSlots.WOOL);
    public static final ModelTemplate DESK = create("desk/template_desk", ModTextureSlots.FRONT, ModTextureSlots.SIDE, ModTextureSlots.TOP, ModTextureSlots.TOP_MIDDLE);
    public static final ModelTemplate DESK_CENTER = create("desk/template_desk_center", ModTextureSlots.FRONT, ModTextureSlots.MIDDLE, ModTextureSlots.SIDE, ModTextureSlots.TOP_MIDDLE, ModTextureSlots.TOP_SIDE);
    public static final ModelTemplate DESK_LEFT = create("desk/template_desk_left", ModTextureSlots.FRONT, ModTextureSlots.MIDDLE, ModTextureSlots.SIDE, ModTextureSlots.TOP, ModTextureSlots.TOP_MIDDLE, ModTextureSlots.TOP_SIDE);
    public static final ModelTemplate DESK_RIGHT = create("desk/template_desk_right", ModTextureSlots.FRONT, ModTextureSlots.MIDDLE, ModTextureSlots.SIDE, ModTextureSlots.TOP, ModTextureSlots.TOP_MIDDLE, ModTextureSlots.TOP_SIDE);
    public static final ModelTemplate DESK_DRAWER = create("desk/template_desk_drawer", ModTextureSlots.FRONT, ModTextureSlots.SIDE, ModTextureSlots.TOP, ModTextureSlots.TOP_MIDDLE);
    public static final ModelTemplate DESK_DRAWER_CENTER = create("desk/template_desk_drawer_center", ModTextureSlots.FRONT, ModTextureSlots.MIDDLE, ModTextureSlots.SIDE, ModTextureSlots.TOP_MIDDLE, ModTextureSlots.TOP_SIDE);
    public static final ModelTemplate DESK_DRAWER_LEFT = create("desk/template_desk_drawer_left", ModTextureSlots.FRONT, ModTextureSlots.MIDDLE, ModTextureSlots.SIDE, ModTextureSlots.TOP, ModTextureSlots.TOP_MIDDLE, ModTextureSlots.TOP_SIDE);
    public static final ModelTemplate DESK_DRAWER_RIGHT = create("desk/template_desk_drawer_right", ModTextureSlots.FRONT, ModTextureSlots.MIDDLE, ModTextureSlots.SIDE, ModTextureSlots.TOP, ModTextureSlots.TOP_MIDDLE, ModTextureSlots.TOP_SIDE);
    public static final ModelTemplate CURTAIN = create("curtain/template_curtain", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_BOTTOM = create("curtain/template_curtain_bottom", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_FULL = create("curtain/template_curtain_full", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_FULL_BOTTOM = create("curtain/template_curtain_full_bottom", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_FULL_MIRRORED = create("curtain/template_curtain_full_mirrored", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_FULL_MIRRORED_BOTTOM = create("curtain/template_curtain_full_mirrored_bottom", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_MIRRORED = create("curtain/template_curtain_mirrored", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate CURTAIN_MIRRORED_BOTTOM = create("curtain/template_curtain_mirrored_bottom", TextureSlot.TOP, TextureSlot.DOWN);
    public static final ModelTemplate FABRIC_DESK_LAMP = create("template_fabric_desk_lamp", ModTextureSlots.COLOR);
    public static final ModelTemplate FABRIC_DESK_LAMP_ON = create("template_fabric_desk_lamp_on", ModTextureSlots.COLOR);

    public static ModelTemplate create(String name, TextureSlot... textureSlots) {
        return new ModelTemplate(Optional.of(Identifier.fromNamespaceAndPath(ValhelsiaFurniture.MOD_ID, "block/" + name)), Optional.empty(), textureSlots);
    }
}
