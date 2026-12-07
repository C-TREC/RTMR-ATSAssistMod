package jp.kaiz.atsassistmod.ifttt;

import jp.kaiz.atsassistmod.utils.KaizUtils;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * 1.7.10 CommandBlockLogic subclass: name "ATSA IFTTT Executer(x, y, z)", permission level 2, position = the block
 * (ChunkCoordinates, the block corner), own chat output dropped; ops are informed of its commands when the
 * commandBlockOutput game rule is on (1.7.10 CommandHandler), commands only when command blocks are enabled.
 */
public class IFTTTCommandSender implements CommandSource {
    private final BlockEntity tile;
    private int returnValue;

    public IFTTTCommandSender(BlockEntity tile) {
        this.tile = tile;
    }

    public String getCommandSenderName() {
        return "ATSA IFTTT Executer" + String.format("(%s, %s, %s)", this.tile.getBlockPos().getX(), this.tile.getBlockPos().getY(), this.tile.getBlockPos().getZ());
    }

    @Override
    public void sendSystemMessage(Component component) {
    }

    @Override
    public boolean acceptsSuccess() {
        return false;
    }

    @Override
    public boolean acceptsFailure() {
        return false;
    }

    @Override
    public boolean shouldInformAdmins() {
        return this.tile.getLevel() != null && this.tile.getLevel().getGameRules().getBoolean(GameRules.RULE_COMMANDBLOCKOUTPUT);
    }

    public void executeCommand(String command) {
        if (!KaizUtils.isServer()) {
            this.returnValue = 0;
        }

        MinecraftServer server = this.tile.getLevel() != null ? this.tile.getLevel().getServer() : null;

        if (server != null && server.isCommandBlockEnabled() && this.tile.getLevel() instanceof ServerLevel level) {
            String name = this.getCommandSenderName();
            CommandSourceStack source = new CommandSourceStack(this, Vec3.atLowerCornerOf(this.tile.getBlockPos()), Vec2.ZERO, level, 2,
                    name, Component.literal(name), server, null);
            int[] result = new int[1];
            source = source.withCallback((context, success, value) -> result[0] = value);
            server.getCommands().performPrefixedCommand(source, command);
            this.returnValue = result[0];
        } else {
            this.returnValue = 0;
        }
    }
}
