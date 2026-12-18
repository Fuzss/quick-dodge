package fuzs.quickdodge.common.network;

import fuzs.puzzleslib.common.api.network.v4.MessageSender;
import fuzs.puzzleslib.common.api.network.v4.PlayerSet;
import fuzs.puzzleslib.common.api.network.v4.message.MessageListener;
import fuzs.puzzleslib.common.api.network.v4.message.play.ServerboundPlayMessage;
import fuzs.quickdodge.common.QuickDodge;
import fuzs.quickdodge.common.config.ServerConfig;
import fuzs.quickdodge.common.handler.DodgeEffectsHandler;
import fuzs.quickdodge.common.init.ModSoundEvents;
import fuzs.quickdodge.common.util.DodgeDirection;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityEvent;

public record ServerboundTriggerDodgeMessage(DodgeDirection dodgeDirection) implements ServerboundPlayMessage {
    public static final StreamCodec<ByteBuf, ServerboundTriggerDodgeMessage> STREAM_CODEC = StreamCodec.composite(
            DodgeDirection.STREAM_CODEC,
            ServerboundTriggerDodgeMessage::dodgeDirection,
            ServerboundTriggerDodgeMessage::new);

    @Override
    public MessageListener<Context> getListener() {
        return new MessageListener<Context>() {
            @Override
            public void accept(Context context) {
                ServerLevel serverLevel = context.level();
                ServerPlayer serverPlayer = context.player();
                if (!DodgeEffectsHandler.hasEnoughFoodToDodge(serverPlayer)) {
                    return;
                }

                if (QuickDodge.CONFIG.get(ServerConfig.class).dodgeSound) {
                    serverLevel.playSound(null,
                            serverPlayer,
                            ModSoundEvents.DODGE.value(),
                            SoundSource.PLAYERS,
                            1.0F,
                            4.0F + serverLevel.getRandom().nextFloat());
                }

                if (QuickDodge.CONFIG.get(ServerConfig.class).poofParticles) {
                    serverLevel.broadcastEntityEvent(serverPlayer, EntityEvent.POOF);
                }

                serverPlayer.setInvulnerableTime(Math.max(serverPlayer.getInvulnerableTime(),
                        QuickDodge.CONFIG.get(ServerConfig.class).invincibilityTicks));
                serverPlayer.causeFoodExhaustion(DodgeEffectsHandler.getDodgeExhaustion(serverPlayer));
                DodgeEffectsHandler.setDodging(serverPlayer);
                MessageSender.broadcast(PlayerSet.nearPlayer(serverPlayer),
                        new ClientboundPlayDodgeAnimationMessage(serverPlayer.getId(),
                                ServerboundTriggerDodgeMessage.this.dodgeDirection));
            }
        };
    }
}
