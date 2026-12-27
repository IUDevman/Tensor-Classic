package vegas.tensor.feature.hacks;

import net.minecraft.src.EntityPlayer;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 05-02-2026
 */

@Hack.Info(name = "Capes", category = Category.Client, enabled = true, description = "Gives you and any defined players the custom Tensor cape.")
public final class Capes extends Hack {

    @Override
    public void onEnable(boolean isNull) {
        if (isNull) {
            return;
        }

        this.refreshCapes();
    }

    @Override
    public void onDisable(boolean isNull) {
        if (isNull) {
            return;
        }

        this.refreshCapes();
    }

    public void refreshCapes() {
        this.getFilteredLoadedEntities().parallelStream().forEach(entity -> {
            if (entity instanceof EntityPlayer) {
                entity.updateCloak();
            }
        });
    }
}
