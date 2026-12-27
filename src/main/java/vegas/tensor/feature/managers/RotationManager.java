package vegas.tensor.feature.managers;

import net.minecraft.src.Packet12PlayerLook;
import vegas.tensor.backend.events.variable.Packet10FlyingEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.rotation.Rotation;
import vegas.tensor.misc.helpers.rotation.RotationPriority;
import vegas.tensor.misc.imp.manager.Manager;

import java.util.Comparator;
import java.util.HashMap;

/**
 * @author Hoosiers
 * @since 04-22-2026
 */

public final class RotationManager implements Manager {

    private final HashMap<Integer, Rotation> rotationQueue = new HashMap<>();

    private Mode rotationMode = Mode.None;

    @Override
    public String getName() {
        return "RotationManager";
    }

    @Override
    public void onLoad(TensorLogger LOGGER) {
        this.rotationQueue.clear();
    }

    @Override
    public void onSave(TensorLogger LOGGER) {
        this.rotationQueue.clear();
    }

    public void setRotationMode(Mode mode) {
        if (!mode.equals(Mode.Intercept)) {
            this.rotationQueue.clear();
        }

        this.rotationMode = mode;
    }

    public void addToRotationQueue(Rotation rotation, RotationPriority priority) {
        this.addToRotationQueue(rotation, priority.value());
    }

    public void addToRotationQueue(Rotation rotation, int priority) {
        if (rotation.alwaysSendPacket && this.rotationMode != Mode.Packet) {
            this.sendPacketBypass(new Packet12PlayerLook(rotation.yaw, rotation.pitch, true));
        }

        switch (this.rotationMode) {
            case None:
                break;
            case Client:
                this.getPlayer().rotationPitch = rotation.pitch;
                this.getPlayer().rotationYaw = rotation.yaw;
                break;
            case Intercept:
                this.rotationQueue.put(priority, rotation);
                break;
            case Packet:
                this.sendPacketBypass(new Packet12PlayerLook(rotation.yaw, rotation.pitch, true));
                break;
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<Packet10FlyingEvent> packet10FlyingEventAction = this.addEventAction(this, new EventAction<>(Packet10FlyingEvent.class, event -> {
        if (this.rotationQueue.isEmpty()) {
            return;
        }

        int maxPriority = this.rotationQueue.keySet().stream().max(Comparator.comparing(integer -> integer)).get();

        Rotation maxPriorityRotation = this.rotationQueue.get(maxPriority);

        if (maxPriorityRotation != null) {
            if (event.isCancelled()) {
                this.sendPacketBypass(new Packet12PlayerLook(maxPriorityRotation.yaw, maxPriorityRotation.pitch, true));

            } else {
                event.packet.pitch = maxPriorityRotation.pitch;
                event.packet.yaw = maxPriorityRotation.yaw;
            }

            this.rotationQueue.clear();
        }
    }));

    public enum Mode {
        None,
        Intercept,
        Packet,
        Client
    }
}
