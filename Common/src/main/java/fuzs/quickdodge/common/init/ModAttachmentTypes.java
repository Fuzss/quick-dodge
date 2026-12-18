package fuzs.quickdodge.common.init;

import fuzs.puzzleslib.common.api.attachment.v4.DataAttachmentRegistry;
import fuzs.puzzleslib.common.api.attachment.v4.DataAttachmentType;
import fuzs.quickdodge.common.QuickDodge;
import fuzs.quickdodge.common.attachment.DodgeData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypeIds;

public class ModAttachmentTypes {
    public static final DataAttachmentType<Entity, DodgeData> DODGE_DATA = DataAttachmentRegistry.<DodgeData>entityBuilder()
            .defaultValue(EntityTypeIds.PLAYER, DodgeData.DEFAULT)
            .build(QuickDodge.id("dodge_data"));

    public static void bootstrap() {
        // NO-OP
    }
}
