package fuzs.quickdodge.common.handler;

import fuzs.puzzleslib.common.api.item.v2.EnchantingHelper;
import fuzs.quickdodge.common.QuickDodge;
import fuzs.quickdodge.common.attachment.DodgeData;
import fuzs.quickdodge.common.config.CommonConfig;
import fuzs.quickdodge.common.config.ServerConfig;
import fuzs.quickdodge.common.init.ModAttachmentTypes;
import fuzs.quickdodge.common.init.ModAttributes;
import fuzs.quickdodge.common.init.ModEnchantmentEffectComponentTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class DodgeEffectsHandler {
    /**
     * This is for how long the speed boost from dodging lasts; make it sync up with the pose change.
     */
    public static final int DODGE_MOMENTUM_TICKS = 8;
    /**
     * This is for how long the animation takes to play, used for invulnerability ticks.
     */
    public static final int DODGE_ANIMATION_TICKS = 15;

    public static void onStartPlayerTick(Player player) {
        DodgeData dodgeData = ModAttachmentTypes.DODGE_DATA.getOrDefault(player, DodgeData.DEFAULT);
        if (dodgeData.isDodging()) {
            DodgeData.Mutable mutable = dodgeData.mutable();
            mutable.setOriginalBoundingBox(player.getBoundingBox());
            ModAttachmentTypes.DODGE_DATA.set(player, mutable.toImmutable());
        }
    }

    public static void onPlayerTickEnd(Player player) {
        DodgeData dodgeData = ModAttachmentTypes.DODGE_DATA.getOrDefault(player, DodgeData.DEFAULT);
        if (dodgeData.isDodging()) {
            DodgeData.Mutable mutable = dodgeData.mutable();
            mutable.decrementRemainingDodgeTicks();
            if (mutable.getOriginalBoundingBox() != null) {
                checkBashAttack(player, mutable.getOriginalBoundingBox(), mutable);
            }

            if (mutable.getRemainingDodgeTicks() == 0) {
                mutable.clearBashedEntityIds();
                mutable.setOriginalBoundingBox(null);
            }

            ModAttachmentTypes.DODGE_DATA.set(player, mutable.toImmutable());
        }
    }

    /**
     * @see LivingEntity#checkAutoSpinAttack(AABB, AABB)
     */
    private static void checkBashAttack(Player player, AABB boundingBoxBeforeBash, DodgeData.Mutable dodgeData) {
        AABB aABB = boundingBoxBeforeBash.minmax(player.getBoundingBox());
        // we need this on the client, so it has to be an unfiltered value
        int entityBashingBonus = (int) EnchantingHelper.getUnfilteredValueEffectBonus(player,
                ModEnchantmentEffectComponentTypes.ENTITY_BASHING.value());
        if (dodgeData.bashedEntityIds().size() < entityBashingBonus) {
            List<Entity> list = player.level().getEntities(player, aABB);
            if (!list.isEmpty()) {
                for (Entity entity : list) {
                    if (entity instanceof LivingEntity && !dodgeData.bashedEntityIds().contains(entity.getId())) {
                        if (player.level() instanceof ServerLevel serverLevel) {
                            int bashingDamageBonus = (int) EnchantingHelper.getEntityFilteredValueEffectBonus(
                                    serverLevel,
                                    player,
                                    ModEnchantmentEffectComponentTypes.BASHING_DAMAGE.value());
                            attackEntityWithDamage(player, entity, bashingDamageBonus);
                        }
                        dodgeData.addBashedEntityId(entity.getId());
                        if (dodgeData.bashedEntityIds().size() == entityBashingBonus) {
                            player.setDeltaMovement(player.getDeltaMovement().scale(-0.2));
                            break;
                        }
                    }
                }

                return;
            }
        }

        if (player.horizontalCollision) {
            dodgeData.setRemainingDodgeTicks(0);
        }
    }

    private static void attackEntityWithDamage(Player player, Entity entity, int damageAmount) {
        boolean autoSpinAttack = player.isAutoSpinAttack();
        float autoSpinAttackDmg = player.autoSpinAttackDmg;
        ItemStack autoSpinAttackItemStack = player.autoSpinAttackItemStack;
        player.autoSpinAttackDmg = damageAmount;
        player.autoSpinAttackItemStack = ItemStack.EMPTY;
        player.setLivingEntityFlag(4, true);
        player.attack(entity);
        player.autoSpinAttackDmg = autoSpinAttackDmg;
        player.autoSpinAttackItemStack = autoSpinAttackItemStack;
        player.setLivingEntityFlag(4, autoSpinAttack);
    }

    public static void setDodging(Player player) {
        if (QuickDodge.CONFIG.get(ServerConfig.class).shrinkSizeWhilstDodging) {
            DodgeData.Mutable mutable = ModAttachmentTypes.DODGE_DATA.getOrDefault(player, DodgeData.DEFAULT).mutable();
            mutable.setRemainingDodgeTicks(DODGE_MOMENTUM_TICKS);
            mutable.setOriginalBoundingBox(player.getBoundingBox());
            ModAttachmentTypes.DODGE_DATA.set(player, mutable.toImmutable());
        }
    }

    public static boolean isDodging(Player player) {
        return ModAttachmentTypes.DODGE_DATA.getOrDefault(player, DodgeData.DEFAULT).isDodging();
    }

    /**
     * @see Player#hasEnoughFoodToDoExhaustiveManoeuvres()
     */
    public static boolean hasEnoughFoodToDodge(Player player) {
        return player.getFoodData().hasEnoughFood() || player.getAbilities().mayfly;
    }

    public static float getDodgeExhaustion(Player player) {
        double baseDodgeStrength = QuickDodge.CONFIG.get(CommonConfig.class).dodgeStrength;
        double exhaustion = QuickDodge.CONFIG.get(ServerConfig.class).dodgeExhaustion;
        if (baseDodgeStrength > 0.0) {
            exhaustion *= player.getAttributeValue(ModAttributes.DODGE_STRENGTH) / baseDodgeStrength;
        } else {
            exhaustion = 0.0;
        }

        return (float) Math.max(0.0, exhaustion);
    }
}
