package vegas.tensor.misc.imp.manager;

import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-18-2026
 */

public interface Manager extends Globals {

    String getName();

    default void load(TensorLogger LOGGER) {
        LOGGER.log("Loaded: " + this.getName(), TensorLogger.Level.INFO);

        this.onLoad(LOGGER);
    }

    default void onLoad(TensorLogger LOGGER) {

    }

    default void save(TensorLogger LOGGER) {
        LOGGER.log("Saved: " + this.getName(), TensorLogger.Level.INFO);

        this.onSave(LOGGER);
    }

    default void onSave(TensorLogger LOGGER) {

    }

    default void onLoadPost(TensorLogger LOGGER) {

    }

    default int getPostOrder() {
        return PostLoadOrder.DEFAULT.getValue();
    }
}
