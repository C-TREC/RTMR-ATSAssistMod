package jp.kaiz.atsassistmod.gui.parts;

import jp.kaiz.atsassistmod.gui.GuiTextureManager;
import jp.kaiz.atsassistmod.ifttt.IFTTTContainer;
import tw.com.c_trec.rtmr.ngtlib.renderer.compat.GL11;
import tw.com.c_trec.rtmr.compat.gui.FontRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class GuiDummyButtonIFTTTContainer extends GuiDummyButtonLayer {
    private final IFTTTContainer ifcb;

    public GuiDummyButtonIFTTTContainer(int xPos, int yPos, IFTTTContainer ifcb) {
        super(xPos, yPos, ifcb instanceof IFTTTContainer.This ? GuiTextureManager.IFTTTContainer0.texture : GuiTextureManager.IFTTTContainer1.texture, 90 / 256F);
        this.ifcb = ifcb;
    }

    @Override
    public void drawButton(Minecraft mc, int x, int y, float partialTicks) {
        super.drawButton(mc, x, y, partialTicks);
        if (this.visible) {
            FontRenderer fontRenderer = FontRenderer.get();
            GL11.glPushMatrix();
            GL11.glTranslatef(1.0F, 1.0F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            fontRenderer.drawStringWithShadow(this.ifcb.getTitle(), this.x + 3, this.y, 0xFFFFFF);
            String[] explanation = this.ifcb.getExplanation();
            switch (explanation.length) {
                case 2:
                    fontRenderer.drawString(explanation[1], this.x + 10, this.y + 21, 0x000000);
                case 1:
                    fontRenderer.drawString(explanation[0], this.x + 10, this.y + 11, 0x000000);
            }
            GL11.glPopMatrix();
        }
    }
}
