package jp.kaiz.atsassistmod.render;

import jp.kaiz.atsassistmod.api.TrainControllerClient;
import jp.kaiz.atsassistmod.api.TrainControllerClientManager;
import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtectionType;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetTrain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

/** 1.7.10 HUD text (RenderGameOverlayEvent.Pre HOTBAR): ATO / TASC / limit / train protection of the driven train */
@Environment(EnvType.CLIENT)
public class TrainGuiRender {
    private final Minecraft mc;
    private int width;
    private int height;
    private GuiGraphics graphics;

    public TrainGuiRender(Minecraft mc) {
        this.mc = mc;
    }

    public void onRenderGui(GuiGraphics graphics) {
        Minecraft mc = this.mc;
        Player player = mc.player;
        if (player == null || !player.isPassenger() || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        this.width = graphics.guiWidth();
        this.height = graphics.guiHeight();
        this.graphics = graphics;

        if (player.getVehicle() instanceof EntityTrainBase) {
            if (((EntityTrainBase) player.getVehicle()).isControlCar()) {
                this.renderTrainGui((EntityTrainBase) player.getVehicle());
            }
        }
    }

    private void drawStringWithShadow(Font font, String text, int x, int y, int color) {
        this.graphics.drawString(font, text, x, y, color, true);
    }

    private void renderTrainGui(EntityTrainBase train) {
        TrainControllerClient tcc;
        if ((tcc = TrainControllerClientManager.getTCC(train)) != null) {
            if (tcc.isNotShowHud()) {
                return;
            }
            Font fontrenderer = this.mc.font;
            ModelSetTrain model = train.getResourceState().getResourceSet();

            String atoSpeed = tcc.isATO() ? String.valueOf(tcc.getATOSpeed()) : "off";
            String tascSpeed = tcc.isTASC() ? String.valueOf(tcc.getTASCDistance()) : "off";
            int atc = tcc.getATCSpeed();
            String limitSpeed = atc == Integer.MAX_VALUE ? "---" : String.valueOf(atc);
            String tpSpeed = tcc.getTrainProtectionSpeed() == Integer.MAX_VALUE ? "---" : String.valueOf(tcc.getTrainProtectionSpeed());
            TrainProtectionType tpType = tcc.getTrainProtectionType();


            if (model != null && !model.getConfig().notDisplayCab) {
                //cab表示あり
                int k = this.width / 2;

                int color = tcc.isManualDrive() ? 0xFF0000 : 0x00FF00;
                //ATO
                this.drawStringWithShadow(fontrenderer, "ATO : " + atoSpeed, k + 160, this.height - 40, color);

                //TASC
                this.drawStringWithShadow(fontrenderer, "TASC : " + tascSpeed, k + 160, this.height - 30, color);

                //Limit
                this.drawStringWithShadow(fontrenderer, "Limit: " + limitSpeed, k + 160, this.height - 20, 0x00FF00);

                //TrainProtection
                if (tpType != TrainProtectionType.NONE) {
                    this.drawStringWithShadow(fontrenderer, tpType.getDisplayName() + ": " + tpSpeed, k + 160, this.height - 10, 0x00FF00);
                }

            } else {
                int fixHeight = 50;

                int color = tcc.isManualDrive() ? 0xFF0000 : 16777215;
                //cab表示なし
                //TrainProtection
                if (tpType != TrainProtectionType.NONE) {
                    this.drawStringWithShadow(fontrenderer, tpType.getDisplayName() + " : " + tpSpeed, 2, this.height - (fixHeight += 10), 16777215);
                }

                //Limit
                this.drawStringWithShadow(fontrenderer, "Limit : " + limitSpeed, 2, this.height - (fixHeight += 10), 16777215);

                //TASC
                this.drawStringWithShadow(fontrenderer, "TASC : " + tascSpeed, 2, this.height - (fixHeight += 10), color);

                //ATO
                this.drawStringWithShadow(fontrenderer, "ATO : " + atoSpeed, 2, this.height - (fixHeight += 10), color);
            }
        }
    }
}
