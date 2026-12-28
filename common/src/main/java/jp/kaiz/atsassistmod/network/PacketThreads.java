package jp.kaiz.atsassistmod.network;

import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;

/**
 * The world and the controller maps belong to the game thread, so the packet handler bodies run there, in arrival order,
 * at the next task point (the start of the next tick at the latest).
 */
final class PacketThreads {
    private PacketThreads() {
    }

    static void server(MessageContext ctx, java.util.function.Consumer<ServerPlayer> body) {
        ServerPlayer player = ctx.getServerHandler().player;
        player.server.execute(() -> body.accept(player));
    }

    @Environment(EnvType.CLIENT)
    static void client(Runnable body) {
        Minecraft.getInstance().execute(body);
    }
}
