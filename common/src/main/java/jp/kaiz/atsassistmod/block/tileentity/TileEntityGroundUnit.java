package jp.kaiz.atsassistmod.block.tileentity;

import jp.kaiz.atsassistmod.ATSAssistBlock;
import jp.kaiz.atsassistmod.CommonProxy;
import jp.kaiz.atsassistmod.block.GroundUnit;
import jp.kaiz.atsassistmod.block.GroundUnitType;
import jp.kaiz.atsassistmod.controller.SpeedOrder;
import jp.kaiz.atsassistmod.controller.TrainControllerManager;
import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtectionType;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public abstract class TileEntityGroundUnit extends TileEntityCustom {
    //編成単位での管理
    protected long formationID;
    //レッドストーン連動
    protected boolean linkRedStone;
    //外に出すレッドストーン
    private int redStoneOutput;

    protected TileEntityGroundUnit(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public final void readFromNBT(CompoundTag tag) {
        this.formationID = tag.getLong("formationID");
        this.linkRedStone = tag.getBoolean("linkRedStone");
        this.redStoneOutput = tag.getInt("redStoneOutput");
        this.readNBT(tag);
    }

    protected abstract void readNBT(CompoundTag tag);

    @Override
    public final void writeToNBT(CompoundTag tag) {
        tag.putLong("formationID", this.formationID);
        tag.putBoolean("linkRedStone", this.linkRedStone);
        tag.putInt("redStoneOutput", this.redStoneOutput);
        this.writeNBT(tag);
    }

    protected abstract void writeNBT(CompoundTag tag);

    protected int xCoord() {
        return this.worldPosition.getX();
    }

    protected int yCoord() {
        return this.worldPosition.getY();
    }

    protected int zCoord() {
        return this.worldPosition.getZ();
    }

    /** 1.7.10 World#isBlockIndirectlyGettingPowered at this block */
    protected boolean isBlockIndirectlyGettingPowered() {
        return this.level.hasNeighborSignal(this.worldPosition);
    }

    /** 1.7.10 World#getEntitiesWithinAABB(EntityTrainBase.class, box) */
    /**
     * port (user decision 2026-12-12): a TASC distance counted from where the train touched this unit, not from where
     * it was when the unit saw it (up to one tick of travel later, and that tick's travel is still taken off at the end
     * of the server tick)
     */
    protected double fromTouch(EntityTrainBase train, double distance) {
        double[] p = TrainControllerManager.getTrainController(train).passedThisTick(train,
                new AABB(this.xCoord(), this.yCoord(), this.zCoord(), this.xCoord() + 1, this.yCoord() + 4, this.zCoord() + 1));
        return distance - p[0] + p[1];
    }

    protected List<EntityTrainBase> getTrains(double x0, double y0, double z0, double x1, double y1, double z1) {
        return this.level.getEntitiesOfClass(EntityTrainBase.class, new AABB(x0, y0, z0, x1, y1, z1));
    }

    @Override
    public void updateEntity() {
        if (!this.level.isClientSide) {
            if (!this.linkRedStone || this.isBlockIndirectlyGettingPowered()) {//レッドストーン確認
                List<?> list = this.getTrains(
                        this.xCoord(), this.yCoord(), this.zCoord(), this.xCoord() + 1, this.yCoord() + 3, this.zCoord() + 1);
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
            }
            this.formationID = 0;
        }
    }

    public int getRedStoneOutput() {
        return this.redStoneOutput;
    }

    public void setRedStoneOutput(int power) {
        if (this.redStoneOutput != power) {
            this.redStoneOutput = power;
            this.notifyBlockChange(this.getBlockType());
        }
    }

    protected abstract void onTick(EntityTrainBase train);

    /** port: 1.7.10 getType() (BlockEntity#getType is the 1.20.4 block entity type) */
    public abstract GroundUnitType getGroundUnitType();

    public void setLinkRedStone(boolean linkRedStone) {
        this.linkRedStone = linkRedStone;
    }

    public boolean isLinkRedStone() {
        return linkRedStone;
    }

    /** 1.7.10 markDirty + getDescriptionPacket + markBlockForUpdate + notifyBlockChange(blockGroundUnit) */
    protected void markDirtyAndNotify() {
        this.setChanged();
        this.markBlockForUpdate();
        this.notifyBlockChange(ATSAssistBlock.blockGroundUnit);
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> BlockEntityType<T> type(Class<T> c) {
        return CommonProxy.typeOf(c);
    }

    //パケット用共通パーツ

    public interface Speed {
        void setSpeedLimit(int speedLimit);

        int getSpeedLimit();
    }

    public interface Distance {
        void setDistance(double distance);

        double getDistance();
    }

    public interface TrainDistance {
        void setUseTrainDistance(boolean useTrainDistance);

        boolean isUseTrainDistance();
    }

    public static class None extends TileEntityGroundUnit {
        public None(BlockPos pos, BlockState state) {
            super(type(None.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {

        }

        @Override
        public void writeNBT(CompoundTag tag) {

        }

        @Override
        public void onTick(EntityTrainBase train) {

        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.None;
        }
    }

    public static class ATCSpeedLimitNotice extends TileEntityGroundUnit implements Speed, Distance, TrainDistance {
        private int speedLimit;
        private double distance;
        private boolean autoBrake;
        private boolean useTrainDistance;

        public ATCSpeedLimitNotice(BlockPos pos, BlockState state) {
            super(type(ATCSpeedLimitNotice.class), pos, state);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            SpeedOrder speedOrder = new SpeedOrder(this.speedLimit, this.isUseTrainDistance() ? this.distance - train.getResourceState().getResourceSet().getConfig().trainDistance : this.distance, this.autoBrake);
            TrainControllerManager.getTrainController(train).addSpeedOrder(speedOrder);
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.speedLimit = tag.getInt("speedLimit");
            this.distance = tag.getDouble("distance");
            this.autoBrake = tag.getBoolean("autoBrake");
            this.useTrainDistance = tag.getBoolean("trainDistance");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putInt("speedLimit", this.speedLimit);
            tag.putDouble("distance", this.distance);
            tag.putBoolean("autoBrake", this.autoBrake);
            tag.putBoolean("trainDistance", this.useTrainDistance);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATC_SpeedLimit_Notice;
        }

        @Override
        public void setSpeedLimit(int speedLimit) {
            this.speedLimit = speedLimit;
        }

        @Override
        public int getSpeedLimit() {
            return this.speedLimit;
        }

        @Override
        public void setDistance(double distance) {
            this.distance = distance;
        }

        @Override
        public double getDistance() {
            return this.distance;
        }

        public void setAutoBrake(boolean autoBrake) {
            this.autoBrake = autoBrake;
        }

        public boolean isAutoBrake() {
            return autoBrake;
        }

        @Override
        public void setUseTrainDistance(boolean useTrainDistance) {
            this.useTrainDistance = useTrainDistance;
        }

        @Override
        public boolean isUseTrainDistance() {
            return this.useTrainDistance;
        }
    }

    /** ATCSpeedLimitCancel / ATCSpeedLimitReset: 4 blocks high, optionally the last car of the formation */
    private static void updateCancel(TileEntityGroundUnit te, boolean useTrainDistance) {
        if (!te.level.isClientSide) {
            if (!te.linkRedStone || te.isBlockIndirectlyGettingPowered()) {//レッドストーン確認
                List<?> list = te.getTrains(
                        te.xCoord(), te.yCoord(), te.zCoord(), te.xCoord() + 1, te.yCoord() + 4, te.zCoord() + 1);
                if (!list.isEmpty()) {
                    EntityTrainBase train = (EntityTrainBase) list.get(0);
                    if (useTrainDistance) {
                        if (train.getFormation().size() == 1) {
                            te.onTick(train);
                            return;
                        } else if (!train.isControlCar() && (train.getConnectedTrain(0) == null || train.getConnectedTrain(1) == null)) {
                            te.onTick(train);
                            return;
                        }
                    } else {
                        if (train.isControlCar()) {
                            te.onTick(train);
                            return;
                        }
                    }
                }
            }
            te.formationID = 0;
        }
    }

    public static class ATCSpeedLimitCancel extends TileEntityGroundUnit implements TrainDistance {
        //編成最後尾で解除
        private boolean useTrainDistance;

        public ATCSpeedLimitCancel(BlockPos pos, BlockState state) {
            super(type(ATCSpeedLimitCancel.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.useTrainDistance = tag.getBoolean("lateCancel");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putBoolean("lateCancel", useTrainDistance);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            if (this.formationID != train.getFormation().id) {
                TrainControllerManager.getTrainController(train).removeSpeedLimit();
                this.formationID = train.getFormation().id;
            }
        }

        @Override
        public void updateEntity() {
            updateCancel(this, this.useTrainDistance);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATC_SpeedLimit_Cancel;
        }

        @Override
        public void setUseTrainDistance(boolean useTrainDistance) {
            this.useTrainDistance = useTrainDistance;
        }

        @Override
        public boolean isUseTrainDistance() {
            return this.useTrainDistance;
        }
    }

    public static class ATCSpeedLimitReset extends TileEntityGroundUnit implements TrainDistance {
        //編成最後尾で解除
        private boolean useTrainDistance;

        public ATCSpeedLimitReset(BlockPos pos, BlockState state) {
            super(type(ATCSpeedLimitReset.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.useTrainDistance = tag.getBoolean("lateCancel");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putBoolean("lateCancel", useTrainDistance);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            if (this.formationID != train.getFormation().id) {
                TrainControllerManager.getTrainController(train).removeAllSpeedLimit();
                this.formationID = train.getFormation().id;
            }
        }

        @Override
        public void updateEntity() {
            updateCancel(this, this.useTrainDistance);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATC_SpeedLimit_Reset;
        }

        @Override
        public void setUseTrainDistance(boolean useTrainDistance) {
            this.useTrainDistance = useTrainDistance;
        }

        @Override
        public boolean isUseTrainDistance() {
            return this.useTrainDistance;
        }
    }

    public static class TASCStopPositionNotice extends TileEntityGroundUnit implements Distance, TrainDistance {
        private double distance;
        private boolean trainDistance;
        private byte version;

        public TASCStopPositionNotice(BlockPos pos, BlockState state) {
            super(type(TASCStopPositionNotice.class), pos, state);
            this.version = 1;
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.distance = tag.getDouble("distance");
            this.trainDistance = tag.getBoolean("trainDistance");
            this.version = tag.getByte("version");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putDouble("distance", this.distance);
            tag.putBoolean("trainDistance", this.trainDistance);
            tag.putByte("version", this.version);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).tascController.enable(this.fromTouch(train, this.isUseTrainDistance() ? this.distance + 1.5d - train.getResourceState().getResourceSet().getConfig().trainDistance : this.distance + 1.5d));
        }

        @Override
        public void updateEntity() {
            if (!level.isClientSide) {
                if (this.version == 0) {
                    this.distance -= 2;
                    this.version = 1;
                    this.markDirtyAndNotify();
                }
            }
            super.updateEntity();
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.TASC_StopPotion_Notice;
        }

        @Override
        public void setDistance(double distance) {
            this.distance = distance;
        }

        @Override
        public double getDistance() {
            return this.distance;
        }

        @Override
        public void setUseTrainDistance(boolean useTrainDistance) {
            this.trainDistance = useTrainDistance;
        }

        @Override
        public boolean isUseTrainDistance() {
            return this.trainDistance;
        }
    }

    public static class TASCDisable extends TileEntityGroundUnit {
        public TASCDisable(BlockPos pos, BlockState state) {
            super(type(TASCDisable.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {

        }

        @Override
        public void writeNBT(CompoundTag tag) {

        }

        @Override
        public void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).tascController.disable();
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.TASC_Cancel;
        }
    }

    public static class TASCStopPositionCorrection extends TileEntityGroundUnit implements Distance, TrainDistance {
        private double distance;
        private boolean trainDistance;
        private byte version;

        public TASCStopPositionCorrection(BlockPos pos, BlockState state) {
            super(type(TASCStopPositionCorrection.class), pos, state);
            version = 1;
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.distance = tag.getDouble("distance");
            this.trainDistance = tag.getBoolean("trainDistance");
            this.version = tag.getByte("version");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putDouble("distance", this.distance);
            tag.putBoolean("trainDistance", this.trainDistance);
            tag.putByte("version", this.version);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).tascController.setStopDistance(this.fromTouch(train, this.isUseTrainDistance() ? this.distance + 1.5d - train.getResourceState().getResourceSet().getConfig().trainDistance : this.distance + 1.5d));
        }

        @Override
        public void updateEntity() {
            if (!level.isClientSide) {
                if (this.version == 0) {
                    this.distance -= 2;
                    this.version = 1;
                    this.markDirtyAndNotify();
                }
            }
            super.updateEntity();
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.TASC_StopPotion_Correction;
        }

        @Override
        public void setDistance(double distance) {
            this.distance = distance;
        }

        @Override
        public double getDistance() {
            return this.distance;
        }

        @Override
        public void setUseTrainDistance(boolean useTrainDistance) {
            this.trainDistance = useTrainDistance;
        }

        @Override
        public boolean isUseTrainDistance() {
            return this.trainDistance;
        }
    }

    public static class TASCStopPosition extends TileEntityGroundUnit {
        public TASCStopPosition(BlockPos pos, BlockState state) {
            super(type(TASCStopPosition.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {
        }

        @Override
        public void writeNBT(CompoundTag tag) {
        }

        @Override
        public void updateEntity() {
            if (!this.level.isClientSide) {
                List<?> list = this.getTrains(
                        this.xCoord(), this.yCoord(), this.zCoord(), this.xCoord() + 1, this.yCoord() + 3, this.zCoord() + 1);
                if (!list.isEmpty()) {
                    EntityTrainBase train = (EntityTrainBase) list.get(0);
                    if (this.linkRedStone) {//逆転前以外でも
                        this.onTick(train);
                        return;
                    } else {
                        if (train.isControlCar()) {
                            this.onTick(train);
                            return;
                        }
                    }
                }
                this.setRedStoneOutput(0);
            }
        }

        @Override
        public void onTick(EntityTrainBase train) {
            this.setRedStoneOutput(train.getSpeed() == 0F ? train.getFormation().size() : 0);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.TASC_StopPotion;
        }
    }

    public static class ATODepartureSignal extends TileEntityGroundUnit implements Speed {
        private int speedLimit;

        public ATODepartureSignal(BlockPos pos, BlockState state) {
            super(type(ATODepartureSignal.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.speedLimit = tag.getInt("speedLimit");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putInt("speedLimit", this.speedLimit);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).enableATO(this.speedLimit);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATO_Departure_Signal;
        }


        @Override
        public void setSpeedLimit(int speedLimit) {
            this.speedLimit = speedLimit;
        }

        @Override
        public int getSpeedLimit() {
            return this.speedLimit;
        }
    }

    public static class ATODisable extends TileEntityGroundUnit {
        public ATODisable(BlockPos pos, BlockState state) {
            super(type(ATODisable.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {

        }

        @Override
        public void writeNBT(CompoundTag tag) {

        }

        @Override
        public void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).disableATO();
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATO_Cancel;
        }
    }

    public static class ATOChangeSpeed extends TileEntityGroundUnit implements Speed {
        private int speedLimit;

        public ATOChangeSpeed(BlockPos pos, BlockState state) {
            super(type(ATOChangeSpeed.class), pos, state);
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.speedLimit = tag.getInt("speedLimit");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putInt("speedLimit", this.speedLimit);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).setMaxSpeed(this.speedLimit);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATO_Change_Speed;
        }


        @Override
        public void setSpeedLimit(int speedLimit) {
            this.speedLimit = speedLimit;
        }

        @Override
        public int getSpeedLimit() {
            return this.speedLimit;
        }
    }

    public static class TrainStateSet extends TileEntityGroundUnit {
        private byte[] states;

        public TrainStateSet(BlockPos pos, BlockState state) {
            super(type(TrainStateSet.class), pos, state);
            states = new byte[]{
                    -1,
                    -9,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,};
        }

        @Override
        public void readNBT(CompoundTag tag) {
            this.states = tag.getByteArray("state");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putByteArray("state", states);
        }

        @Override
        public void onTick(EntityTrainBase train) {
            for (int i = 0; i < 12; i++) {
                if (i == 3) {
                    continue;
                }
                if (states[i] < TrainState.getStateType(i).min) {
                    continue;
                }
                if (i == TrainState.TrainStateType.State_TrainDir.id) {
                    train.setTrainDirection(states[i]);
                    continue;
                }
                train.setTrainStateData(i, states[i]);
            }

        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.TrainState_Set;
        }

        public byte[] getStates() {
            return this.states;
        }

        public void setStates(byte[] states) {
            this.states = states;
        }

        @Override
        public void updateEntity() {
            if (!this.level.isClientSide) {
                if (this.isBlockIndirectlyGettingPowered()) {//レッドストーン確認
                    List<?> list = this.getTrains(
                            this.xCoord() - 1, this.yCoord(), this.zCoord() - 1, this.xCoord() + 2, this.yCoord() + 3, this.zCoord() + 2);
                    if (!list.isEmpty()) {
                        EntityTrainBase train = (EntityTrainBase) list.get(0);
                        if (this.linkRedStone) {//逆転前以外でも
                            this.onTick(train);
                        } else {
                            if (train.isControlCar()) {
                                this.onTick(train);
                            }
                        }
                    }
                }
            }
        }
    }

    public static class ChangeTrainProtection extends TileEntityGroundUnit {
        private byte version;
        private int tpType;

        public ChangeTrainProtection(BlockPos pos, BlockState state) {
            this(pos, state, TrainProtectionType.NONE);
        }


        public ChangeTrainProtection(BlockPos pos, BlockState state, TrainProtectionType type) {
            super(type(ChangeTrainProtection.class), pos, state);
            this.version = 1;
            this.tpType = type.id;
        }


        @Override
        protected void readNBT(CompoundTag tag) {
            this.version = tag.getByte("version");
            this.tpType = tag.getInt("tpType");
        }

        @Override
        public void writeNBT(CompoundTag tag) {
            tag.putByte("version", this.version);
            tag.putInt("tpType", this.tpType);
        }

        @Override
        public void updateEntity() {
            if (!level.isClientSide) {
                switch (this.version) {
                    case 0:
                        this.tpType = TrainProtectionType.ATACS.id;
                        this.version = 1;
                        break;
                    case 1:
                        super.updateEntity();
                        break;
                }
            }
        }

        @Override
        protected void onTick(EntityTrainBase train) {
            TrainControllerManager.getTrainController(train).setTrainProtection(TrainProtectionType.getType(this.tpType));
//            TrainControllerManager.getTrainController(train).enableTrainProtection(TrainProtectionType.ATACS);
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.CHANGE_TP;
        }

        public void setTPType(TrainProtectionType type) {
            this.tpType = type.id;
        }

        public TrainProtectionType getTPType() {
            return TrainProtectionType.getType(this.tpType);
        }
    }

    public static class ATACSDisable extends TileEntityGroundUnit {
        public ATACSDisable(BlockPos pos, BlockState state) {
            super(type(ATACSDisable.class), pos, state);
        }

        @Override
        protected void readNBT(CompoundTag tag) {
        }

        @Override
        public void writeNBT(CompoundTag tag) {
        }

        @Override
        protected void onTick(EntityTrainBase train) {
//            TrainControllerManager.getTrainController(train).disableTrainProtection();
        }

        @Override
        public void updateEntity() {
            if (!level.isClientSide) {
                BlockPos pos = this.worldPosition;
                this.level.setBlock(pos, ATSAssistBlock.blockGroundUnit.defaultBlockState().setValue(GroundUnit.META, 14), 3);
                ((ChangeTrainProtection) this.level.getBlockEntity(pos)).setTPType(TrainProtectionType.NONE);
                BlockState state = this.level.getBlockState(pos);
                this.level.sendBlockUpdated(pos, state, state, 3);
                this.level.updateNeighborsAt(pos, ATSAssistBlock.blockGroundUnit);
            }
        }

        @Override
        public GroundUnitType getGroundUnitType() {
            return GroundUnitType.ATACS_Disable;
        }
    }
}
