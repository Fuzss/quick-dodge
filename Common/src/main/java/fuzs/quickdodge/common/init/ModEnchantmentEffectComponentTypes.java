package fuzs.quickdodge.common.init;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;

public class ModEnchantmentEffectComponentTypes {
    /**
     * @see EnchantmentEffectComponents#MOB_EXPERIENCE
     */
    public static final Holder.Reference<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> BASHING_DAMAGE = ModRegistry.REGISTRIES.register(
            Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
            "bashing_damage",
            () -> DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                    .persistent(EnchantmentEffectComponents.validatedListCodec(ConditionalEffect.codec(
                            EnchantmentValueEffect.CODEC), LootContextParamSets.ENCHANTED_ENTITY))
                    .build());
    public static final Holder.Reference<DataComponentType<EnchantmentValueEffect>> ENTITY_BASHING = ModRegistry.REGISTRIES.register(
            Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
            "entity_bashing",
            () -> DataComponentType.<EnchantmentValueEffect>builder().persistent(EnchantmentValueEffect.CODEC).build());
    public static final Holder.Reference<DataComponentType<Unit>> DODGE_WHILST_AIRBORNE = ModRegistry.REGISTRIES.register(
            Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
            "dodge_whilst_airborne",
            () -> DataComponentType.<Unit>builder().persistent(Unit.CODEC).build());

    public static void bootstrap() {
        // NO-OP
    }
}
