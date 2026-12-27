package vegas.tensor.feature.managers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.src.EntityOtherPlayerMP;
import vegas.tensor.backend.events.variable.UpdateCapeEvent;
import vegas.tensor.feature.hacks.Capes;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.imp.manager.Manager;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 05-02-2026
 */

public final class CapeManager implements Manager {

    @Override
    public String getName() {
        return "CapeManager";
    }

    private String CAPE_URL = "https://raw.githubusercontent.com/IUDevman/gamesense-assets/refs/heads/main/files/tensor/cape.png";

    private final ArrayList<String> CAPED_PLAYERS = new ArrayList<>();

    @Override
    public void onLoad(TensorLogger LOGGER) {
        this.checkCapeURL(LOGGER);

        this.addCapedPlayer("go_hoosiers");
        this.addCapedPlayer("_lukflug");

        this.loadCapes(LOGGER);
    }

    @Override
    public void onSave(TensorLogger LOGGER) {
        this.saveCapes(LOGGER);
    }

    @SuppressWarnings("unused")
    private final EventAction<UpdateCapeEvent> updateCapeEventAction = this.addEventAction(this, new EventAction<>(UpdateCapeEvent.class, event -> {
        if (!this.shouldRenderCapes()) {
            return;
        }

        if (this.isCapedPlayer(event.username)) {
            event.playerCloakUrl = this.CAPE_URL;
            event.cancel();
        }
    }));

    private void checkCapeURL(TensorLogger LOGGER) {
        try {
            URL link = new URL(this.CAPE_URL);
            HttpURLConnection connection = (HttpURLConnection) link.openConnection();

            connection.setRequestMethod("GET");

            if (connection.getResponseCode() != 200) {
                throw new Exception();
            }

        } catch (Exception ignored) {
            LOGGER.log("Failed to load cape (URL is broken)!", TensorLogger.Level.WARN);
            this.CAPE_URL = "broken";
        }
    }

    private void loadCapes(TensorLogger LOGGER) {
        try {
            Path path = Paths.get(this.getConfigManager().getConfigPath() + this.getName() + ".json");

            if (!Files.exists(path)) return;

            JsonObject jsonObject = this.getConfigManager().getJsonObjectFromPath(path);
            JsonArray jsonArray = jsonObject.get("Capes").getAsJsonArray();

            this.clearCapedPlayers();
            jsonArray.forEach(jsonElement -> this.addCapedPlayer(jsonElement.getAsString()));

        } catch (Exception ignored) {
            LOGGER.log("Failed to load config for: " + this.getName(), TensorLogger.Level.ERROR);
        }
    }

    private void saveCapes(TensorLogger LOGGER) {
        try {
            Path path = Paths.get(this.getConfigManager().getConfigPath() + this.getName() + ".json");
            this.getConfigManager().registerFile(path);

            JsonObject jsonObject = new JsonObject();
            JsonArray jsonArray = new JsonArray();

            this.getCapedPlayers().forEach(jsonArray::add);
            jsonObject.add("Capes", jsonArray);

            this.getConfigManager().createAndWrite(path, jsonObject);
        } catch (Exception ignored) {
            LOGGER.log("Failed to load config for: " + this.getName(), TensorLogger.Level.ERROR);
        }
    }

    public ArrayList<String> getCapedPlayers() {
        return this.CAPED_PLAYERS;
    }

    public void clearCapedPlayers() {
        this.getCapedPlayers().clear();
        this.refreshCapeRenders();
    }

    public void addCapedPlayer(String name) {
        this.getCapedPlayers().add(name.toLowerCase());
        this.refreshCapeRenders();
    }

    public void removeCapedPlayer(String name) {
        this.getCapedPlayers().remove(name.toLowerCase());
        this.refreshCapeRenders();
    }

    public boolean isCapedPlayer(EntityOtherPlayerMP entity) {
        return this.isCapedPlayer(entity.username);
    }

    public boolean isCapedPlayer(String name) {
        if (this.getPlayer().username.equalsIgnoreCase(name)) {
            return true;
        }

        return this.getCapedPlayers().contains(name.toLowerCase());
    }

    private boolean shouldRenderCapes() {
        if (this.CAPE_URL.equalsIgnoreCase("broken")) {
            return false;
        }

        Capes capes = this.getHackManager().getHack(Capes.class);

        return capes != null && capes.isEnabled();
    }

    private void refreshCapeRenders() {
        if (this.failsNullCheck()) {
            return;
        }

        Capes capes = this.getHackManager().getHack(Capes.class);

        if (capes != null && capes.isEnabled()) {
            capes.refreshCapes();
        }
    }
}
