package vegas.tensor.misc.imp.setting;

/**
 * @author Hoosiers
 * @since 03-18-2026
 */

//Note: Don't go implement this and expect your weird custom NumberSettings to work flawlessly in the GUI.
public interface NumberSetting<T> extends Setting<T> {

    T getMin();

    T getMax();

    String getUnits();
}
