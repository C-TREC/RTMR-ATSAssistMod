package jp.kaiz.atsassistmod.gui;

import jp.kaiz.atsassistmod.ATSAssistCore;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityGroundUnit;
import jp.kaiz.atsassistmod.block.tileentity.TileEntityIFTTT;
import tw.com.c_trec.rtmr.compat.gui.IGuiHandler;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.IResourceSelector;
import jp.ngt.rtm.modelpack.state.DataMap;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 1.7.10 IGuiHandler (client screens only, no containers). The DataMap editor works on RTM tile entities with a
 * resource state (1.7.10 IModelSelector, 1.12 / port IResourceSelector).
 */
public class ATSAssistGUIHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int ID, Player player, Level world, int x, int y, int z) {
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, Player player, Level world, int x, int y, int z) {
        return Client.get(ID, player, world, x, y, z);
    }

    /** client classes only reached on the client */
    private static final class Client {
        static Object get(int ID, Player player, Level world, int x, int y, int z) {
            BlockPos pos = new BlockPos(x, y, z);
            if (ID == ATSAssistCore.guiId_GroundUnit) {
                return new GUIGroundUnit((TileEntityGroundUnit) player.level().getBlockEntity(pos));
            } else if (ID == ATSAssistCore.guiId_StationAnnounce) {
                return new GUIStationAnnounce();
            } else if (ID == ATSAssistCore.guiId_IFTTT) {
                return new GUIIFTTTMaterial((TileEntityIFTTT) player.level().getBlockEntity(pos));
            } else if (ID == ATSAssistCore.guiId_TrainProtectionSelector) {
                EntityTrainBase train;
                if (player.isPassenger() && player.getVehicle() instanceof EntityTrainBase) {
                    train = (EntityTrainBase) player.getVehicle();
                    if (train.isControlCar()) {
                        if (train.getFormation() == null) {
                            player.sendSystemMessage(Component.literal("編成データがありません。車両を置きなおしてください。"));
                            return null;
                        }
                        return new GUITrainProtectionSelector();
                    }
                }
            } else if (ID == ATSAssistCore.guiId_DataMapEditor) {
                BlockEntity tileEntity = world.getBlockEntity(pos);
                if (tileEntity instanceof IResourceSelector) {
                    ResourceState<?> resourceState = ((IResourceSelector<?>) tileEntity).getResourceState();
                    if (resourceState != null) {
                        DataMap dataMap = resourceState.dataMap;
                        if (dataMap != null) {
//						dataMap.setString("test" + new Random().nextInt(), "test", 1);
                            return new GUIDataMapEditor((IResourceSelector<?>) tileEntity, dataMap);
                        }
                    }
                }
            }
            return null;
        }
    }
}
