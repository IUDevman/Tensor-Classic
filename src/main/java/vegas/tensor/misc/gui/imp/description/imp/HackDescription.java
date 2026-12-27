package vegas.tensor.misc.gui.imp.description.imp;

import vegas.tensor.misc.gui.imp.description.GUIDescription;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Hack;

import java.awt.*;
import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 09-20-2026
 */

public final class HackDescription implements GUIDescription {

    private final Hack hack;
    private final String combinedDescription;

    private ArrayList<String> descriptionOverflow = null;
    private int maxTextLength = 0;

    public HackDescription(Hack hack) {
        this.hack = hack;

        this.combinedDescription = ChatColor.YELLOW.text() + this.hack.NAME + ":" + ChatColor.WHITE.text() + " " + this.hack.DESCRIPTION;

        if (this.stringWidth(this.combinedDescription) > this.getMaxTextLength()) {
            ArrayList<String> orderedStrings = new ArrayList<>();

            String[] split = this.combinedDescription.split(" ");

            String toAdd = "";

            for (int i = 0; i < split.length; i++) {
                String chunk = split[i];

                int lengthPre = toAdd.isEmpty() ? 0 : this.stringWidth(toAdd);
                int lengthChunk = this.stringWidth(chunk);

                if (lengthPre + lengthChunk + 1 <= this.getMaxTextLength()) {
                    toAdd = toAdd + " " + chunk;
                    continue;
                }

                if (lengthPre + lengthChunk + 1 > this.getMaxTextLength()) {
                    orderedStrings.add(toAdd);
                    toAdd = this.getPreviousChatColor(toAdd) + chunk;
                }
            }

            if (!toAdd.isEmpty()) {
                orderedStrings.add(toAdd);
            }

            this.descriptionOverflow = orderedStrings;

            for (String toTest : this.descriptionOverflow) {
                int testLength = this.stringWidth(toTest);

                if (testLength > this.maxTextLength) {
                    this.maxTextLength = testLength;
                }
            }
        }
    }

    @Override
    public Object getObject() {
        return this.hack;
    }

    @Override
    public void render(int posX, int posY, Color fillColor, Color outlineColor) {
        this.renderSimple(posX, posY, fillColor, outlineColor, this.combinedDescription, this.descriptionOverflow, this.maxTextLength);
    }
}
