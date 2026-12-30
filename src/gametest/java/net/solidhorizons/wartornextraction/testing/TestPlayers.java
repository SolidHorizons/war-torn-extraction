package net.solidhorizons.wartornextraction.testing;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;

public final class TestPlayers {
    public static ServerPlayer create(GameTestHelper helper, GameType gameType) {
        var server = helper.getLevel().getServer();
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "regression-test"), false);
        var player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        var position = helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
        player.setPos(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
        player.setNoGravity(true);
        // Let the normal server connection finish its initial load timeout.
        for (int tick = 0; tick < 60; tick++) player.connection.tickClientLoadTimeout();
        player.setGameMode(gameType);
        player.setHealth(player.getMaxHealth());
        return player;
    }
    private TestPlayers() {}
}
