package fuzs.quickdodge.common.client.handler;

import fuzs.puzzleslib.common.api.item.v2.EnchantingHelper;
import fuzs.puzzleslib.common.api.network.v4.MessageSender;
import fuzs.quickdodge.common.QuickDodge;
import fuzs.quickdodge.common.config.ClientConfig;
import fuzs.quickdodge.common.config.ServerConfig;
import fuzs.quickdodge.common.handler.DodgeEffectsHandler;
import fuzs.quickdodge.common.init.ModAttributes;
import fuzs.quickdodge.common.init.ModEnchantmentEffectComponentTypes;
import fuzs.quickdodge.common.network.ServerboundTriggerDodgeMessage;
import fuzs.quickdodge.common.util.DodgeDirection;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class MovementInputHandler {
    private static final double MINIMUM_DODGING_IMPULSE_SQUARE = Math.pow(0.8, 2.0);

    @Nullable
    private static DodgeDirection lastDodgeDirection;
    private static int dodgeTriggerTime;
    private static boolean hasEnoughImpulseToStartDodging;
    private static int dodgingCooldown = 0;

    public static void singleTapHandler(LocalPlayer player) {
        DodgeDirection dodgeDirection = DodgeDirection.byMoveVector(player.input.getMoveVector(),
                DodgeDirection.FORWARD);
        handleDodge(player, dodgeDirection);
    }

    public static void onMovementInputUpdate(LocalPlayer player, ClientInput clientInput) {
        if (dodgingCooldown > 0) {
            dodgingCooldown--;
        }

        if (QuickDodge.CONFIG.get(ClientConfig.class).doubleTapMode) {
            doubleTapInputHandler(player);
        }
    }

    public static void doubleTapInputHandler(LocalPlayer player) {
        if (dodgeTriggerTime > 0) {
            dodgeTriggerTime--;
        }

        Vec2 moveVector = player.input.getMoveVector();
        if (moveVector.lengthSquared() >= MINIMUM_DODGING_IMPULSE_SQUARE) {
            if (!hasEnoughImpulseToStartDodging) {
                DodgeDirection dodgeDirection = DodgeDirection.byMoveVector(moveVector, null);
                if (dodgeDirection != null && lastDodgeDirection == dodgeDirection && dodgeTriggerTime > 0) {
                    handleDodge(player, dodgeDirection);
                } else {
                    lastDodgeDirection = dodgeDirection;
                    dodgeTriggerTime = QuickDodge.CONFIG.get(ClientConfig.class).doubleTapTicks;
                }
            }
            hasEnoughImpulseToStartDodging = true;
        } else {
            hasEnoughImpulseToStartDodging = false;
        }

        if (QuickDodge.CONFIG.get(ClientConfig.class).preventDoubleTapSprinting) {
            player.sprintTriggerTime = 0;
        }
    }

    private static void handleDodge(LocalPlayer player, DodgeDirection dodgeDirection) {
        if (dodgingCooldown == 0 && isAbleToDodge(player)) {
            // TODO add back feathers and do this on the server
            int dodgeCost = player.onGround() ? QuickDodge.CONFIG.get(ServerConfig.class).dodgeCost :
                    QuickDodge.CONFIG.get(ServerConfig.class).dodgeCostWhilstAirborne;

            Vec3 vec3 = getMoveVector(player, dodgeDirection);
            // we do not need Entity::push, as this is on the client
            player.setDeltaMovement(player.getDeltaMovement()
                    .add(vec3.x(), QuickDodge.CONFIG.get(ServerConfig.class).dodgeHeight, vec3.z));

            dodgingCooldown = QuickDodge.CONFIG.get(ServerConfig.class).cooldownTime;
            DodgeEffectsHandler.setDodging(player);
            PlayerAnimationHandler.playPlayerAnimation(player, dodgeDirection);
            MessageSender.broadcast(new ServerboundTriggerDodgeMessage(dodgeDirection));
        }
    }

    private static Vec3 getMoveVector(Player player, DodgeDirection dodgeDirection) {
        BlockPos blockPos = player.getBlockPosBelowThatAffectsMyMovement();
        float blockFriction = player.level().getBlockState(blockPos).getBlock().getFriction();
        float frictionInfluencedSpeed = player.getFrictionInfluencedSpeed(blockFriction);
        return Entity.getInputVector(new Vec3(dodgeDirection.getLeftImpulse(), 0.0, dodgeDirection.getForwardImpulse()),
                frictionInfluencedSpeed * (float) player.getAttributeValue(ModAttributes.DODGE_STRENGTH),
                player.getYRot());
    }

    private static boolean isAbleToDodge(Player player) {
        if (!player.onGround() && !EnchantingHelper.has(player,
                ModEnchantmentEffectComponentTypes.DODGE_WHILST_AIRBORNE.value())) {
            return false;
        } else if (player.isPassenger() || player.isSleeping() || player.hasEffect(MobEffects.BLINDNESS)) {
            return false;
        } else if (player.isShiftKeyDown() || player.isUnderWater() || player.isUsingItem()) {
            return false;
        } else if (player.getAbilities().flying || player.isFallFlying() || player.isAutoSpinAttack()) {
            return false;
        } else {
            return true;
        }
    }
}
