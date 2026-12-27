package vegas.tensor.misc.imp.plugin;

import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.rotation.Rotation;
import vegas.tensor.misc.imp.Globals;
import vegas.tensor.misc.imp.command.Command;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.manager.Manager;

/**
 * @author Hoosiers
 * @since 05-10-2026
 */

@SuppressWarnings("unused")
public interface PluginGlobal extends Globals {

    default void addAndLoadManager(Manager manager) {
        this.addAndLoadManager(this.getTensorLogger(), manager);
    }

    default void addAndLoadManager(TensorLogger LOGGER, Manager manager) {
        this.getTensor().MANAGERS.put(manager.getClass(), manager);

        manager.load(LOGGER);
    }

    default void addHack(Hack hack) {
        this.getHackManager().addHack(hack);
        this.getHackManager().postSortHacks();
    }

    default void addCommand(Command command) {
        this.getCommandManager().addCommand(command);
        this.getCommandManager().postSortCommands();
    }

    default void addPluginRotationToQueue(Rotation rotation, int priority) {
        this.getRotationManager().addToRotationQueue(rotation, priority);
    }
}
