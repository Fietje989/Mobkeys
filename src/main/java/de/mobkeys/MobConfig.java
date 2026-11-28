package de.mobkeys;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Speichert die Zuordnung Slot -> Mob + Anzahl in config/mobkeys.json. */
public class MobConfig {
	public static final int SLOT_COUNT = 6;
	public static final int MAX_COUNT = 100;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String[] DEFAULT_MOBS = {"chicken", "creeper", "zombie", "pig", "cow", "skeleton"};
	private static final int[] DEFAULT_COUNTS = {1, 1, 5, 1, 1, 3};

	public static class Slot {
		public String mob = "chicken";
		public int count = 1;

		public Slot() {
		}

		public Slot(String mob, int count) {
			this.mob = mob;
			this.count = count;
		}
	}

	public List<Slot> slots = new ArrayList<>();

	private static MobConfig instance;

	public static synchronized MobConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("mobkeys.json");
	}

	private static MobConfig load() {
		MobConfig cfg = null;
		Path path = file();
		if (Files.exists(path)) {
			try {
				String json = Files.readString(path, StandardCharsets.UTF_8);
				cfg = GSON.fromJson(json, MobConfig.class);
			} catch (Exception e) {
				System.err.println("[mobkeys] Konfiguration konnte nicht gelesen werden, nutze Standardwerte: " + e);
			}
		}
		if (cfg == null) {
			cfg = new MobConfig();
		}
		cfg.sanitize();
		cfg.save();
		return cfg;
	}

	/** Stellt sicher, dass genau SLOT_COUNT gueltige Slots existieren. */
	void sanitize() {
		if (slots == null) {
			slots = new ArrayList<>();
		}
		while (slots.size() < SLOT_COUNT) {
			int i = slots.size();
			slots.add(new Slot(DEFAULT_MOBS[i], DEFAULT_COUNTS[i]));
		}
		while (slots.size() > SLOT_COUNT) {
			slots.remove(slots.size() - 1);
		}
		for (int i = 0; i < slots.size(); i++) {
			Slot s = slots.get(i);
			if (s == null) {
				s = new Slot(DEFAULT_MOBS[i], DEFAULT_COUNTS[i]);
				slots.set(i, s);
			}
			if (s.mob == null || s.mob.isBlank()) {
				s.mob = DEFAULT_MOBS[i];
			}
			s.mob = s.mob.trim();
			s.count = Math.max(1, Math.min(MAX_COUNT, s.count));
		}
	}

	public synchronized void save() {
		sanitize();
		try {
			Path path = file();
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
		} catch (IOException e) {
			System.err.println("[mobkeys] Konfiguration konnte nicht gespeichert werden: " + e);
		}
	}
}
