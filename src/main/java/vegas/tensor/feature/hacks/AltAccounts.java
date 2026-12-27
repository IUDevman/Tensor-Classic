package vegas.tensor.feature.hacks;

import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.account.Account;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.GeneralButtonSetting;

/**
 * @author Hoosiers
 * @since 05-20-2026
 */

@Hack.Info(name = "AltAccounts", category = Category.Client, description = "Manager for alternate accounts and their server passwords: Add, remove or set accounts.")
public final class AltAccounts extends Hack {

    public final GeneralButtonSetting buttonWindow = new GeneralButtonSetting("Accounts List", GeneralButtonSetting.ButtonType.ACCOUNTS, "Add, remove, toggle, or set passwords for your alts.") {

        @Override
        public void onChange() {
            if (this.failsNullCheck()) {
                return;
            }

            AltAccounts altAccounts = this.getHackManager().getHack(AltAccounts.class);

            if (altAccounts != null && altAccounts.isEnabled()) {
                this.sendClientMessageWithHeader(ChatColor.RED.text() + "AltAccounts: Relog to update session!");
            }
        }
    };

    @Override
    public void onDisable(boolean isNull) {
        if (this.getMinecraft() == null) {
            return;
        }

        if (!this.getAccountManager().isActiveAccount(this.getAccountManager().getSessionAccount())) {
            this.getAccountManager().setActiveAccount(this.getAccountManager().getSessionAccount());

            if (isNull) {
                this.sendClientMessageWithHeader(ChatColor.RED.text() + "AltAccounts: Relog to fully disable hack!");
            }
        }
    }

    public String getPasswordOverrideForCurrentServer(AutoLogin autoLogin) {
        String password = this.getAccountManager().getPasswordForActiveAccountOnCurrentServer();

        if (password.equalsIgnoreCase(Account.DEFAULT_PASSWORD)) {
            return autoLogin.password.getValue();
        }

        return password;
    }
}
