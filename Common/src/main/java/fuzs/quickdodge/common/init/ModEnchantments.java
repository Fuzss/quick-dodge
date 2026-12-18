package fuzs.quickdodge.common.init;

import fuzs.puzzleslib.common.api.init.v4.ContentRegistrationHelper;
import fuzs.quickdodge.common.QuickDodge;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.AddValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;

public class ModEnchantments {
    public static final ResourceKey<Enchantment> FLEETFOOT = register("fleetfoot");
    public static final ResourceKey<Enchantment> AIRSTRIDE = register("airstride");
    public static final ResourceKey<Enchantment> SHOCKSTEP = register("shockstep");

    private static ResourceKey<Enchantment> register(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, QuickDodge.id(path));
    }

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> itemLookup = context.lookup(Registries.ITEM);
        ContentRegistrationHelper.registerEnchantment(context,
                FLEETFOOT,
                Enchantment.enchantment(Enchantment.definition(itemLookup.getOrThrow(ItemTags.FOOT_ARMOR_ENCHANTABLE),
                                2,
                                3,
                                Enchantment.dynamicCost(5, 9),
                                Enchantment.dynamicCost(20, 9),
                                4,
                                EquipmentSlotGroup.FEET))
                        .withEffect(EnchantmentEffectComponents.ATTRIBUTES,
                                new EnchantmentAttributeEffect(getId(FLEETFOOT),
                                        ModAttributes.DODGE_STRENGTH,
                                        LevelBasedValue.perLevel(0.3F),
                                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE)));
        ContentRegistrationHelper.registerEnchantment(context,
                AIRSTRIDE,
                Enchantment.enchantment(Enchantment.definition(itemLookup.getOrThrow(ItemTags.LEG_ARMOR_ENCHANTABLE),
                                1,
                                1,
                                Enchantment.dynamicCost(25, 25),
                                Enchantment.dynamicCost(75, 25),
                                8,
                                EquipmentSlotGroup.LEGS))
                        .withEffect(ModEnchantmentEffectComponentTypes.DODGE_WHILST_AIRBORNE.value()));
        ContentRegistrationHelper.registerEnchantment(context,
                SHOCKSTEP,
                Enchantment.enchantment(Enchantment.definition(itemLookup.getOrThrow(ItemTags.CHEST_ARMOR_ENCHANTABLE),
                                10,
                                4,
                                Enchantment.dynamicCost(1, 10),
                                Enchantment.constantCost(50),
                                1,
                                EquipmentSlotGroup.CHEST))
                        .withSpecialEffect(ModEnchantmentEffectComponentTypes.ENTITY_BASHING.value(),
                                new AddValue(LevelBasedValue.perLevel(1.0F)))
                        .withEffect(ModEnchantmentEffectComponentTypes.BASHING_DAMAGE.value(),
                                new AddValue(LevelBasedValue.perLevel(4.0F, 2.0F))));
    }

    private static Identifier getId(ResourceKey<?> resourceKey) {
        return resourceKey.identifier().withPrefix(Registries.elementsDirPath(resourceKey.registryKey()) + ".");
    }
}
