package vegas.tensor.feature.hacks;

import vegas.tensor.feature.managers.DiscordManager;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 05-06-2026
 */

@Hack.Info(name = "DiscordRPC", category = Category.Client, enabled = true, description = "Support Tensor and let your friends on Discord know about us with the RPC!")
public final class DiscordRPC extends Hack {

    public final BooleanSetting showUsername = new BooleanSetting("Show Username", true, "Show your player username in the RPC.") {

        @Override
        public void setValue(Boolean value) {
            super.setValue(value);

            if (!this.failsNullCheck()) {
                DiscordRPC discordRPC = this.getHackManager().getHack(DiscordRPC.class);

                if (discordRPC != null && discordRPC.isEnabled()) {
                    DiscordManager discordManager = this.getDiscordManager();

                    if (discordManager != null) {
                        discordManager.updateUsernameCheck(value);
                    }
                }
            }
        }
    };
    public final BooleanSetting showServer = new BooleanSetting("Show Server", true, "Show the server IP you are connected to in the RPC.") {

        @Override
        public void setValue(Boolean value) {
            super.setValue(value);

            if (!this.failsNullCheck()) {
                DiscordRPC discordRPC = this.getHackManager().getHack(DiscordRPC.class);

                if (discordRPC != null && discordRPC.isEnabled()) {
                    DiscordManager discordManager = this.getDiscordManager();

                    if (discordManager != null) {
                        discordManager.updateServerCheck(value);
                    }
                }
            }
        }
    };
    public final IntegerSetting refreshTimeMS = new IntegerSetting("Refresh MS", 15000, 10000, 50000, "Milliseconds", "How frequent the RPC updates itself. Lower values may not be supported by your bandwith!") {

        @Override
        public void setValue(Integer value) {
            super.setValue(value);

            if (!this.failsNullCheck()) {
                DiscordRPC discordRPC = this.getHackManager().getHack(DiscordRPC.class);

                if (discordRPC != null && discordRPC.isEnabled()) {
                    DiscordManager discordManager = this.getDiscordManager();

                    if (discordManager != null) {
                        discordManager.setUpdateTimeMS(value);
                    }
                }
            }
        }
    };
    public final EnumSetting icon = new EnumSetting("Icon", Icon.Tensor, new String[]{
            "This is what icon should be shown in the RPC.",
            "Tensor® Uses the official Tensor logo.",
            "GameSense® Classic OG GameSense logo from my previous client.",
            "Lukflug® My prince..."
    }) {

        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            if (!this.failsNullCheck()) {
                DiscordRPC discordRPC = this.getHackManager().getHack(DiscordRPC.class);

                if (discordRPC != null && discordRPC.isEnabled()) {
                    DiscordManager discordManager = this.getDiscordManager();

                    if (discordManager != null) {
                        discordManager.updateIcon(((Icon) value).value());
                    }
                }
            }
        }
    };

    @Override
    public void onEnable(boolean isNull) {
        this.getDiscordManager().startInstance(this.showUsername.getValue(), this.showServer.getValue(), ((Icon) this.icon.getValue()).value(), this.refreshTimeMS.getValue());
    }

    @Override
    public void onDisable(boolean isNull) {
        this.getDiscordManager().stopInstance();
    }

    private enum Icon {
        Tensor("logo_tensor1_upscale"),
        GameSense("logo_gamesense"),
        Lukflug("logo_lukflug");

        private final String value;

        Icon(String value) {
            this.value = value;
        }

        public String value() {
            return this.value;
        }
    }
}
