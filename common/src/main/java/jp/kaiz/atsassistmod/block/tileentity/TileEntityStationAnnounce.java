package jp.kaiz.atsassistmod.block.tileentity;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** unfinished in 1.7.10: never registered nor created (the station announce block has no tile entity) */
public abstract class TileEntityStationAnnounce extends TileEntityCustom {
    //編成単位での管理
    protected long channelID;

    protected TileEntityStationAnnounce(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        this.channelID = tag.getLong("channelID");
        this.readNBT(tag);
    }

    protected abstract void readNBT(CompoundTag tag);

    @Override
    public void writeToNBT(CompoundTag tag) {
        tag.putLong("channelID", this.channelID);
        this.writeNBT(tag);
    }

    protected abstract void writeNBT(CompoundTag tag);

    @Override
    public void updateEntity() {
    }

    protected abstract void onTick(EntityTrainBase train);

    public static class Base extends TileEntityStationAnnounce {
        //編成単位での管理
        protected long formationID;

        public Base(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        protected void readNBT(CompoundTag tag) {
            this.formationID = tag.getLong("formationID");
        }

        @Override
        protected void writeNBT(CompoundTag tag) {
            tag.putLong("formationID", this.formationID);
        }

        @Override
        public void updateEntity() {
            if (!this.level.isClientSide) {
                int x = this.worldPosition.getX(), y = this.worldPosition.getY(), z = this.worldPosition.getZ();
                List<?> list = this.level.getEntitiesOfClass(EntityTrainBase.class, new AABB(x, y, z, x + 1, y + 3, z + 1));
                if (!list.isEmpty()) {
                    EntityTrainBase train = (EntityTrainBase) list.get(0);
                    if (train.isControlCar()) {
                        if (this.formationID != train.getFormation().id) {
                            this.onTick(train);
                            this.formationID = train.getFormation().id;
                        }
                        return;
                    }
                }
                this.formationID = 0;
            }
        }

        @Override
        protected void onTick(EntityTrainBase train) {

        }
    }
}
