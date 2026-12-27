package vegas.tensor.feature.managers;

import net.minecraft.src.Entity;
import net.minecraft.src.EntityLiving;
import vegas.tensor.backend.events.constant.ChangeWorldEvent;
import vegas.tensor.backend.events.constant.ClientTickEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.manager.Manager;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Hoosiers
 * @since 05-04-2026
 */

public final class EntityListManager implements Manager {

    @Override
    public String getName() {
        return "EntityListManager";
    }

    private final CopyOnWriteArrayList<Entity> FILTERED_LOADED_ENTITIES = new CopyOnWriteArrayList<>();

    @SuppressWarnings("unused")
    private final EventAction<ChangeWorldEvent> changeWorldEventAction = this.addEventAction(this, new EventAction<>(ChangeWorldEvent.class, EventPriority.Highest, event -> this.FILTERED_LOADED_ENTITIES.clear()));

    @SuppressWarnings("unused")
    private final EventAction<ClientTickEvent> clientTickEventAction = this.addEventAction(this, new EventAction<>(ClientTickEvent.class, EventPriority.Highest, event -> {
        this.FILTERED_LOADED_ENTITIES.clear();

        if (this.failsNullCheck()) {
            return;
        }

        List<?> entities = this.getWorld().loadedEntityList;

        for (Object objectEntity : entities) {
            Entity entity = (Entity) objectEntity;

            if (entity == null) {
                continue;
            }

            if (entity instanceof EntityLiving) {
                if (entity.ticksExisted < 1) {
                    continue;
                }

                if (!entity.isEntityAlive()) {
                    continue;
                }
            }

            this.FILTERED_LOADED_ENTITIES.add(entity);
        }
    }));

    public CopyOnWriteArrayList<Entity> getFilteredEntities() {
        return this.FILTERED_LOADED_ENTITIES;
    }
}
