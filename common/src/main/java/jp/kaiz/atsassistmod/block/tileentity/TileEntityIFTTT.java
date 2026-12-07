package jp.kaiz.atsassistmod.block.tileentity;

import jp.kaiz.atsassistmod.CommonProxy;
import jp.kaiz.atsassistmod.ifttt.IFTTTContainer;
import jp.kaiz.atsassistmod.ifttt.IFTTTUtil;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.electric.IProvideElectricity;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TileEntityIFTTT extends TileEntityCustom implements IProvideElectricity {
    //外に出すレッドストーン
    private int redStoneOutput;
    private boolean notFirst, anyMatch;

    private List<IFTTTContainer> thisList = new ArrayList<>();
    private List<IFTTTContainer> thatList = new ArrayList<>();

    public TileEntityIFTTT(BlockPos pos, BlockState state) {
        super(CommonProxy.typeOf(TileEntityIFTTT.class), pos, state);
    }

    @Override
    public final void readFromNBT(CompoundTag tag) {
        this.thisList.clear();
        this.thatList.clear();

        this.redStoneOutput = tag.getInt("redStoneOutput");
        this.notFirst = tag.getBoolean("notFirst");
        this.anyMatch = tag.getBoolean("anyMatch");
        if (tag.contains("iftttThis")) {
            this.thisList = IFTTTUtil.listFromJson(tag.getString("iftttThis"));
        } else {
            ListTag iftttThisList = tag.getList("iftttThisList", Tag.TAG_COMPOUND);
            for (int i = 0; i < iftttThisList.size(); i++) {
                CompoundTag nbt = iftttThisList.getCompound(i);
                IFTTTContainer ifcb = IFTTTUtil.convertClassSafe(nbt.getByteArray("data"));
                if (ifcb != null) {
                    this.thisList.add(ifcb);
                }
            }
        }
        if (tag.contains("iftttThat")) {
            this.thatList = IFTTTUtil.listFromJson(tag.getString("iftttThat"));
        } else {
            ListTag iftttThatList = tag.getList("iftttThatList", Tag.TAG_COMPOUND);
            for (int i = 0; i < iftttThatList.size(); i++) {
                CompoundTag nbt = iftttThatList.getCompound(i);
                IFTTTContainer ifcb = IFTTTUtil.convertClassSafe(nbt.getByteArray("data"));
                if (ifcb != null) {
                    this.thatList.add(ifcb);
                }
            }
        }
    }

    @Override
    public final void writeToNBT(CompoundTag tag) {
        tag.putInt("redStoneOutput", this.redStoneOutput);
        tag.putBoolean("notFirst", this.notFirst);
        tag.putBoolean("anyMatch", this.anyMatch);
        ListTag iftttThisList = new ListTag();
        this.thisList
                .stream()
                .map(IFTTTUtil::convertClassSafe)
                .map(Objects::requireNonNull)
                .map(bytes -> {
                    CompoundTag nbt = new CompoundTag();
                    nbt.putByteArray("data", bytes);
                    return nbt;
                })
                .forEach(iftttThisList::add);
        tag.put("iftttThisList", iftttThisList);
        ListTag iftttThatList = new ListTag();
        this.thatList
                .stream()
                .map(IFTTTUtil::convertClassSafe)
                .map(Objects::requireNonNull)
                .map(bytes -> {
                    CompoundTag nbt = new CompoundTag();
                    nbt.putByteArray("data", bytes);
                    return nbt;
                })
                .forEach(iftttThatList::add);
        tag.put("iftttThatList", iftttThatList);
    }

    private int tick;

    @Override
    public void updateEntity() {
        ++this.tick;
        if (this.tick == Integer.MAX_VALUE) {
            this.tick = 0;
        }
        if (this.thisList.isEmpty() || this.thatList.isEmpty()) {
            return;
        }
        if (!this.level.isClientSide) {
            int x = this.worldPosition.getX(), y = this.worldPosition.getY(), z = this.worldPosition.getZ();
            AABB detect = new AABB(x - 1, y, z - 1, x + 2, y + 4, z + 2);
            List<?> list = this.level.getEntitiesOfClass(EntityTrainBase.class, detect);
            EntityTrainBase train = list.isEmpty() ? null : (EntityTrainBase) list.get(0);
            if ((!this.anyMatch && !this.thisList.isEmpty() && this.thisList.stream().allMatch(iftttContainer -> ((IFTTTContainer.This) iftttContainer).isCondition(this, train)))
                    || (this.anyMatch && this.thisList.stream().anyMatch(iftttContainer -> ((IFTTTContainer.This) iftttContainer).isCondition(this, train)))) {
                this.thatList.forEach(iftttContainer -> ((IFTTTContainer.That) iftttContainer).doThat(this, train, !this.notFirst));
                this.notFirst = true;
            } else if (notFirst) {
                this.thatList.forEach(iftttContainer -> ((IFTTTContainer.That) iftttContainer).finish(this, train));
                this.setRedStoneOutput(0);
                this.notFirst = false;
            }
        }
    }

    public int getTick() {
        return this.tick;
    }

    public int getServerTick() {
        return this.level.isClientSide ? this.getTick() : NGTUtil.getServer().getTickCount();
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

    public void addIFTTT(IFTTTContainer ifcb) {
        if (ifcb instanceof IFTTTContainer.This) {
            if (this.thisList.size() < 6) {
                this.thisList.add(ifcb);
            }
        } else if (ifcb instanceof IFTTTContainer.That) {
            if (this.thatList.size() < 6) {
                this.thatList.add(ifcb);
            }
        }
    }

    public void setIFTTT(IFTTTContainer ifcb, int ifcbIndex) {
        if (ifcb instanceof IFTTTContainer.This) {
            if (this.thisList.size() > ifcbIndex) {
                this.thisList.set(ifcbIndex, ifcb);
            } else {
                this.addIFTTT(ifcb);
            }
        } else if (ifcb instanceof IFTTTContainer.That) {
            if (this.thatList.size() > ifcbIndex) {
                this.thatList.set(ifcbIndex, ifcb);
            } else {
                this.addIFTTT(ifcb);
            }
        }
    }

    public void removeIFTTT(IFTTTContainer ifcb, int ifcbIndex) {
        if (ifcb instanceof IFTTTContainer.This) {
            this.thisList.remove(ifcbIndex);
        } else if (ifcb instanceof IFTTTContainer.That) {
            this.thatList.remove(ifcbIndex);
        }
    }

    public List<IFTTTContainer> getThisList() {
        return this.thisList;
    }

    public List<IFTTTContainer> getThatList() {
        return this.thatList;
    }

    @Override
    public int getElectricity() {
        return 0;
    }

    @Override
    public void setElectricity(int x, int y, int z, int level) {

    }

    public boolean isAnyMatch() {
        return anyMatch;
    }

    public void setAnyMatch(boolean anyMatch) {
        this.anyMatch = anyMatch;
    }
}
