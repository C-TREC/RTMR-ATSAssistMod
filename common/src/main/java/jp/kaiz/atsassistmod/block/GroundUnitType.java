package jp.kaiz.atsassistmod.block;

import jp.kaiz.atsassistmod.block.tileentity.TileEntityGroundUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public enum GroundUnitType {
    //多分tileでid返したほうがいいけど見た目的にこのほうがいい
    None(0) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.None(pos, state);
        }
    }, ATC_SpeedLimit_Notice(1) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATCSpeedLimitNotice(pos, state);
        }
    }, ATC_SpeedLimit_Cancel(2) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATCSpeedLimitCancel(pos, state);
        }
    }, ATC_SpeedLimit_Reset(3) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATCSpeedLimitReset(pos, state);
        }
    }, TASC_StopPotion_Notice(4) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.TASCStopPositionNotice(pos, state);
        }
    }, TASC_Cancel(5) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.TASCDisable(pos, state);
        }
    }, TASC_StopPotion_Correction(6) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.TASCStopPositionCorrection(pos, state);
        }
    }, TASC_StopPotion(7) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.TASCStopPosition(pos, state);
        }
    }, ATO_Departure_Signal(9) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATODepartureSignal(pos, state);
        }
    }, ATO_Cancel(10) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATODisable(pos, state);
        }
    }, ATO_Change_Speed(11) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATOChangeSpeed(pos, state);
        }
    }, TrainState_Set(13) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.TrainStateSet(pos, state);
        }
    }, CHANGE_TP(14) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ChangeTrainProtection(pos, state);
        }
    }, ATACS_Disable(15) {
        @Override
        public TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state) {
            return new TileEntityGroundUnit.ATACSDisable(pos, state);
        }
    };

    public final int id;

    GroundUnitType(int id) {
        this.id = id;
    }

    public static GroundUnitType getType(int par1) {
        for (GroundUnitType type : GroundUnitType.values()) {
            if (type.id == par1) {
                return type;
            }
        }
        return None;
    }

    public abstract TileEntityGroundUnit getNewInstance(BlockPos pos, BlockState state);
}
