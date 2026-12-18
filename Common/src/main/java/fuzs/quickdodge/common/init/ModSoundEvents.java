package fuzs.quickdodge.common.init;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents {
    public static final Holder.Reference<SoundEvent> DODGE = ModRegistry.REGISTRIES.registerSoundEvent("dodge");

    public static void bootstrap() {
        // NO-OP
    }
}
