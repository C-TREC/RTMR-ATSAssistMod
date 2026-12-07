package jp.kaiz.atsassistmod.gui.parts;

import tw.com.c_trec.rtmr.compat.gui.GuiScreen;
import tw.com.c_trec.rtmr.compat.gui.GuiTextField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public abstract class GuiScreenCustom extends GuiScreen {
    protected final List<GuiTextField> textFieldList = new ArrayList<>();

    @Override
    public void drawScreen(int mouseX, int mouseZ, float partialTick) {
        super.drawDefaultBackground();
        this.textFieldList.forEach(GuiTextField::drawTextBox);
        super.drawScreen(mouseX, mouseZ, partialTick);
    }

    @Override
    public void initGui() {
        super.initGui();
        super.buttonList.clear();
        this.textFieldList.clear();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.textFieldList.forEach(GuiTextField::updateCursorCounter);
    }

    @Override
    public void mouseClicked(int x, int y, int btn) throws IOException {
        super.mouseClicked(x, y, btn);
        this.textFieldList.forEach(guiTextField -> guiTextField.mouseClicked(x, y, btn));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
