package jp.kaiz.atsassistmod.gui.parts;

import jp.kaiz.atsassistmod.gui.GuiTextureManager;
import tw.com.c_trec.rtmr.ngtlib.renderer.compat.GL11;
import tw.com.c_trec.rtmr.compat.gui.GuiButton;
import tw.com.c_trec.rtmr.compat.gui.LegacyGui;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class GuiButtonAdd extends GuiButton {

    public GuiButtonAdd(int id, int xPos, int yPos) {
        super(id, xPos, yPos, 18, 18, "");
    }

    @Override
    public void drawButton(Minecraft mc, int x, int y, float partialTicks) {
        if (this.visible) {
            GL11.glPushMatrix();
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            switch (this.getHoverState(this.hovered)) {
                case 1:
                    GL11.glTranslatef(this.x, this.y, 1.0F);
                    GL11.glScalef((35 / 2f) / 256F, (35 / 2f) / 256F, 1.0F);
                    break;
                case 2:
                    GL11.glTranslatef(this.x + 0.875F, this.y + 0.875F, 1.0F);
                    GL11.glScalef((35 / 2f) / 256F * 0.9F, (35 / 2f) / 256F * 0.9F, 1.0F);
                    break;
                default:
                    // 1.7.10 returned without glPopMatrix (disabled buttons only, never happens here)
                    GL11.glPopMatrix();
                    return;
            }
            this.hovered = x >= this.x && y >= this.y && x < this.x + this.width && y < this.y + this.height;
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            LegacyGui.bindTexture(GuiTextureManager.AddButton.texture);
            this.drawTexturedModalRect(0, 0, 0, 0, 256, 256);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glPopMatrix();
            this.mouseDragged(mc, x, y);
        }
    }
}
