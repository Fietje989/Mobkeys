package de.mobkeys;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Spawnt Mobs in der Welt des Spielers (Einzelspieler / LAN-Host). */
public final class Spawner {
	private Spawner() {
	}

	public static void spawn(String mobName, int count) {
		MinecraftClient mc = MinecraftClient.getInstance();
		ClientPlayerEntity player = mc.player;
		if (player == null) {
			return;
		}

		Optional<EntityType<?>> found = MobList.find(mobName);
		if (found.isEmpty()) {
			player.sendMessage(Text.translatable("mobkeys.msg.invalid_mob", String.valueOf(mobName)), true);
			return;
		}

		MinecraftServer server = mc.getServer();
		if (server == null) {
			player.sendMessage(Text.translatable("mobkeys.msg.no_server"), true);
			return;
		}

		final EntityType<?> type = found.get();
		final int amount = Math.max(1, Math.min(MobConfig.MAX_COUNT, count));
		final UUID playerId = player.getUuid();

		// Spawnen muss auf dem Server-Thread passieren.
		server.execute(() -> {
			ServerPlayerEntity serverPlayer = server.getPlayerManager().getPlayer(playerId);
			if (serverPlayer == null) {
				return;
			}
			ServerWorld world = serverPlayer.getServerWorld();
			ThreadLocalRandom random = ThreadLocalRandom.current();
			BlockPos playerPos = BlockPos.ofFloored(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ());

			for (int i = 0; i < amount; i++) {
				double angle = random.nextDouble() * Math.PI * 2.0;
				double distance = 1.5 + random.nextDouble() * 1.5;
				BlockPos pos = BlockPos.ofFloored(
					serverPlayer.getX() + Math.cos(angle) * distance,
					serverPlayer.getY(),
					serverPlayer.getZ() + Math.sin(angle) * distance
				);
				// Nur in freie Luft setzen, sonst direkt an die Spielerposition (verhindert Spawn in Waenden).
				if (!world.isAir(pos) || !world.isAir(pos.up())) {
					pos = playerPos;
				}
				type.spawn(world, pos, SpawnReason.COMMAND);
			}
		});
	}
}
