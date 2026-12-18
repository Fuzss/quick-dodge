package fuzs.quickdodge.common.init;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class ModAttributes {
    public static final Holder.Reference<Attribute> DODGE_STRENGTH = ModRegistry.REGISTRIES.registerAttribute(
            "dodge_strength",
            0.0,
            0.0,
            1024.0);

    public static void bootstrap() {
        // NO-OP
    }
}
