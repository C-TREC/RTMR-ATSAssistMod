package jp.kaiz.atsassistmod.gui;

import jp.kaiz.atsassistmod.utils.DataEntrySet;
import tw.com.c_trec.rtmr.ngtlib.renderer.compat.Keyboard;
import tw.com.c_trec.rtmr.ngtlib.renderer.compat.Mouse;
import tw.com.c_trec.rtmr.compat.gui.FontRenderer;
import tw.com.c_trec.rtmr.compat.gui.GuiButton;
import tw.com.c_trec.rtmr.compat.gui.GuiScreen;
import tw.com.c_trec.rtmr.compat.gui.GuiTextField;
import tw.com.c_trec.rtmr.compat.gui.LegacyGui;
import jp.ngt.rtm.modelpack.IResourceSelector;
import jp.ngt.rtm.modelpack.state.DataMap;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** 1.7.10 DataMap viewer of an RTM tile entity (IModelSelector there, IResourceSelector in the port) */
@Environment(EnvType.CLIENT)
public class GUIDataMapEditor extends GuiScreen {
    protected final List<GuiTextField> textFieldList = new ArrayList<>();
    private final IResourceSelector<?> iModelSelector;
    private int selected = -1;
    private DataMapList dataMapList;
    private final ArrayList<DataEntrySet> dataEntrySetList = new ArrayList<>();
    private DataEntrySet selectedData;
    private int listWidth;

    public GUIDataMapEditor(IResourceSelector<?> iModelSelector, DataMap dataMap) {
        this.iModelSelector = iModelSelector;
        dataMap.getEntries().forEach((s, dataEntry) -> this.dataEntrySetList.add(new DataEntrySet(s, dataEntry)));
    }

    /** 1.7.10 IModelSelector#getModelType */
    private String getModelType() {
        ResourceState<?> state = this.iModelSelector.getResourceState();
        return state == null ? "" : String.valueOf(state.type);
    }

    /** 1.7.10 IModelSelector#getModelName */
    private String getModelName() {
        ResourceState<?> state = this.iModelSelector.getResourceState();
        return state == null ? "" : state.getResourceName();
    }

    //文字の描画
    //横はthis.width
    //縦はthis.height
    //this.fontRendererObj.drawString("ここに文字", 横座標, 縦座標, 白なら0xffffff);
    @Override
    public void drawScreen(int mouseX, int mouseZ, float partialTick) {
        super.drawDefaultBackground();
        this.textFieldList.forEach(GuiTextField::drawTextBox);
        this.dataMapList.drawScreen(mouseX, mouseZ, partialTick);
        this.fontRenderer.drawStringWithShadow("DataMapEditor",
                this.width / 2 - 100, 20, 0xffffff);
        this.fontRenderer.drawStringWithShadow("Type: " + this.getModelType(),
                this.width / 2 - 90, 30, 0xffffff);
        this.fontRenderer.drawStringWithShadow("Name: " + this.getModelName(),
                this.width / 2 - 90, 40, 0xffffff);
        super.drawScreen(mouseX, mouseZ, partialTick);
    }

    //チェックボックスも
    //ボタンはここ
    //this.buttonList.add(new GuiButton(id,横座標,縦座標,横長さ,縦長さ,文字列))
    @Override
    public void initGui() {
        super.initGui();
        super.buttonList.clear();
        this.textFieldList.clear();
//		for (DataEntrySet dataEntrySet : this.dataEntrySetList) {
//			this.listWidth = Math.max(listWidth, getFontRenderer().getStringWidth(dataEntrySet.key) + 10);
//			this.listWidth = Math.max(listWidth, getFontRenderer().getStringWidth(dataEntrySet.value.get().toString()) + 10);
//		}
//		this.listWidth = Math.min(listWidth, 150);
        this.listWidth = 100;
        this.dataMapList = new DataMapList(this, this.dataEntrySetList, this.listWidth);
        this.dataMapList.registerScrollButtons(this.buttonList, 7, 8);
    }

    /** 1.7.10's list read the mouse wheel itself; 1.12-style lists get it from the screen */
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int mouseX = Mouse.getEventX() * this.width / LegacyGui.displayWidth();
        int mouseY = this.height - Mouse.getEventY() * this.height / LegacyGui.displayHeight() - 1;
        this.dataMapList.handleMouseInput(mouseX, mouseY);
    }

    @Override
    public void keyTyped(char par1, int par2) {
        if (par2 == Keyboard.KEY_ESCAPE) {
            this.mc.setScreen(null);
            LegacyGui.setIngameFocus();
            return;
        }
        this.textFieldList.forEach(textField -> textField.textboxKeyTyped(par1, par2));
    }

    @Override
    public void actionPerformed(GuiButton button) {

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

    Minecraft getMinecraftInstance() {
        return this.mc;
    }

    FontRenderer getFontRenderer() {
        return this.fontRenderer;
    }


    /**
     * @param var1
     */
    public void selectDataEntrySetIndex(int var1) {
        this.selected = var1;
        if (var1 >= 0 && var1 <= this.dataEntrySetList.size()) {
            this.selectedData = this.dataEntrySetList.get(this.selected);
        } else {
            this.selectedData = null;
        }
    }

    public boolean dataEntrySetIndexSelected(int var1) {
        return var1 == this.selected;
    }
}
