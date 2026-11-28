package de.mobkeys;

import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Hilfsfunktionen rund um die Minecraft-Mobs. */
public final class MobList {
	private static List<String> cache;

	private MobList() {
	}

	/** Alle per Befehl spawnbaren Entities, alphabetisch. Vanilla-Mobs ohne "minecraft:". */
	public static synchronized List<String> all() {
		if (cache == null) {
			List<String> list = new ArrayList<>();
			for (Identifier id : Registries.ENTITY_TYPE.getIds()) {
				EntityType<?> type = Registries.ENTITY_TYPE.get(id);
				if (type != null && type.isSummonable()) {
					list.add(id.getNamespace().equals("minecraft") ? id.getPath() : id.toString());
				}
			}
			Collections.sort(list);
			cache = list;
		}
		return cache;
	}

	public static Identifier parse(String text) {
		if (text == null) {
			return null;
		}
		return Identifier.tryParse(text.trim().toLowerCase(Locale.ROOT));
	}

	/** Liefert den Typ, wenn der Name existiert und spawnbar ist. */
	public static Optional<EntityType<?>> find(String text) {
		Identifier id = parse(text);
		if (id == null) {
			return Optional.empty();
		}
		Optional<EntityType<?>> type = Registries.ENTITY_TYPE.getOrEmpty(id);
		if (type.isPresent() && type.get().isSummonable()) {
			return type;
		}
		return Optional.empty();
	}

	public static boolean isValid(String text) {
		return find(text).isPresent();
	}

	/** Naechster/vorheriger Mob in der Liste (dir = +1 oder -1). */
	public static String cycle(String current, int dir) {
		List<String> all = all();
		if (all.isEmpty()) {
			return current;
		}
		String normalized = current == null ? "" : current.trim().toLowerCase(Locale.ROOT);
		if (normalized.startsWith("minecraft:")) {
			normalized = normalized.substring("minecraft:".length());
		}
		int idx = all.indexOf(normalized);
		if (idx < 0) {
			idx = dir > 0 ? -1 : 0;
		}
		int next = Math.floorMod(idx + dir, all.size());
		return all.get(next);
	}
}
