package vegas.tensor.backend.mixins;

import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.KnockbackEvent;
import vegas.tensor.backend.events.constant.SocketInitEvent;
import vegas.tensor.backend.events.variable.ChunkChangeEvent;
import vegas.tensor.backend.events.variable.DamageOrAttackPlayerEvent;
import vegas.tensor.backend.events.variable.GeneralPacketEvent;
import vegas.tensor.backend.events.variable.PacketChatReceivedEvent;
import vegas.tensor.feature.hacks.SlimeChunks;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.imp.Globals;

import java.net.Socket;

/**
 * @author Hoosiers
 * @since 03-02-2026
 */

@Mixin(value = NetworkManager.class, priority = MixinPriority.VALUE)
public final class NetworkManagerMixin implements Globals {

    @Inject(method = "readPacket", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"), locals = LocalCapture.CAPTURE_FAILSOFT, cancellable = true)
    public void tensor_onReadPacket(CallbackInfoReturnable<Boolean> cir, int index, Packet packetToRead) {
        if (packetToRead == null) {
            return;
        }

        if (packetToRead instanceof Packet1Login) {
            Packet1Login packet = (Packet1Login) packetToRead;

            SlimeChunks.updateMultiplayerWorldSeed(packet.mapSeed);
        }

        if (this.shouldCallEvent(GeneralPacketEvent.class)) {
            GeneralPacketEvent event = EventCache.getCachedEvent(GeneralPacketEvent.class).withVariables(GeneralPacketEvent.Type.INBOUND, packetToRead).call(true);

            if (event.isCancelled()) {
                cir.setReturnValue(false);
                cir.cancel();
                return;
            }
        }

        if (this.failsNullCheck()) {
            return;
        }

        if (packetToRead instanceof Packet28EntityVelocity) {
            Packet28EntityVelocity packet = (Packet28EntityVelocity) packetToRead;

            if (packet.entityId != this.getPlayer().entityId) {
                return;
            }

            if (!this.shouldCallEvent(KnockbackEvent.class)) {
                return;
            }

            EventCache.getCachedEvent(KnockbackEvent.class).call(true, event -> {

                if (event.isCancelled()) {
                    cir.setReturnValue(false);
                    cir.cancel();
                }
            });

            return;
        }

        if (packetToRead instanceof Packet52MultiBlockChange) {
            Packet52MultiBlockChange packet = (Packet52MultiBlockChange) packetToRead;

            if (!this.shouldCallEvent(ChunkChangeEvent.class)) {
                return;
            }

            EventCache.getCachedEvent(ChunkChangeEvent.class).withVariables(ChunkChangeEvent.Type.MULTI, packet).call(true);
            return;
        }

        if (packetToRead instanceof Packet53BlockChange) {
            Packet53BlockChange packet = (Packet53BlockChange) packetToRead;

            if (!this.shouldCallEvent(ChunkChangeEvent.class)) {
                return;
            }

            EventCache.getCachedEvent(ChunkChangeEvent.class).withVariables(ChunkChangeEvent.Type.SINGLE, packet).call(true);
            return;
        }

        if (packetToRead instanceof Packet3Chat) {
            Packet3Chat packet = (Packet3Chat) packetToRead;

            if (!this.shouldCallEvent(PacketChatReceivedEvent.class)) {
                return;
            }

            EventCache.getCachedEvent(PacketChatReceivedEvent.class).withVariables(packet.message).call(true, event -> {

                if (event.isCancelled()) {
                    cir.setReturnValue(false);
                    cir.cancel();
                }

                if (!event.message.equals(packet.message)) {
                    packet.message = event.message;
                }
            });

            return;
        }

        if ((packetToRead instanceof Packet7UseEntity || packetToRead instanceof Packet8UpdateHealth) && this.shouldCallEvent(DamageOrAttackPlayerEvent.class)) {
            if (packetToRead instanceof Packet7UseEntity) {
                Packet7UseEntity packet = (Packet7UseEntity) packetToRead;

                if (packet.isLeftClick == 1 && packet.targetEntity == this.getPlayer().entityId) {
                    EventCache.getCachedEvent(DamageOrAttackPlayerEvent.class).withVariables(DamageOrAttackPlayerEvent.Type.Attack).call(true);
                }

            } else if (packetToRead instanceof Packet8UpdateHealth) {
                Packet8UpdateHealth packet = (Packet8UpdateHealth) packetToRead;

                boolean lostHealth = this.getPlayer().health - packet.healthMP > 0;

                if (lostHealth) {
                    EventCache.getCachedEvent(DamageOrAttackPlayerEvent.class).withVariables(DamageOrAttackPlayerEvent.Type.Damage).call(true);
                }
            }
        }
    }

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/net/Socket;getRemoteSocketAddress()Ljava/net/SocketAddress;", shift = At.Shift.BEFORE))
    public void tensor_onInitSocket(Socket socket, String threadName, NetHandler netHandler, CallbackInfo ci) {
        if (socket == null) {
            return;
        }

        if (this.getTensor() == null) {
            return;
        }

        if (!this.shouldCallEvent(SocketInitEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(SocketInitEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                try {
                    socket.setTcpNoDelay(true);
                    this.getTensorLogger().log("TCP set to : " + socket.getTcpNoDelay() + "!", TensorLogger.Level.INFO);

                } catch (Exception ignored) {
                    this.getTensorLogger().log("Failed to modify TCP!", TensorLogger.Level.WARN);
                }
            }
        });
    }
}
