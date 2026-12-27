package vegas.tensor.misc.imp.command;

import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-19-2026
 */

public interface Command extends Globals {

    String getName();

    String[] getAcceptedNames();

    String getRegex();

    String getDescription();

    void onCommand(String[] ARGS);

    default String[] getRegexInArray() {
        return this.getRegex().split(" ");
    }

    default boolean shouldParseFullMessage() {
        return false;
    }

    default void onCommand(String fullMessage) {

    }
}
