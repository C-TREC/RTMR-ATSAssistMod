package jp.kaiz.atsassistmod.gui.parts;

import jp.kaiz.atsassistmod.gui.GuiTextureManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GuiButtonDelete extends GuiSmallButtonBase {

    public GuiButtonDelete(int id, int xPos, int yPos) {
        super(id, xPos, yPos, "Del", GuiTextureManager.DeleteButton.texture);
    }
}
