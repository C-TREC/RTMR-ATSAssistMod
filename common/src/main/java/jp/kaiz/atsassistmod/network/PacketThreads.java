package jp.kaiz.atsassistmod.network;

import tw.com.c_trec.rtmr.compat.net.MessageContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;

/**
 * port: 1.7.10 ran these handlers on the network thread, racing the server tick (world edits, controller maps).
 * 1.20.4 asserts / breaks on off-thread world access, so the handler bodies run on the game thread of their side, in
 * arrival order, at the next task point (the start of the next tick at the latest).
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
