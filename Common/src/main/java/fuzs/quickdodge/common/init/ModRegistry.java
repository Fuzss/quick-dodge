package fuzs.quickdodge.common.init;

import fuzs.puzzleslib.common.api.init.v4.registrar.RegistryManager;
import fuzs.quickdodge.common.QuickDodge;

public class ModRegistry {
    static final RegistryManager REGISTRIES = RegistryManager.from(QuickDodge.MOD_ID);

    public static void bootstrap() {
        ModAttributes.bootstrap();
        ModSoundEvents.bootstrap();
        ModEnchantmentEffectComponentTypes.bootstrap();
        ModAttachmentTypes.bootstrap();
    }
}
