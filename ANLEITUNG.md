# Mob Spawn Keys (Fabric, Minecraft 1.21.1)

Du legst Tasten fest, drückst sie, und der Mob spawnt bei dir.

**Ehrlicher Hinweis:** Dieses Projekt ist geschrieben und die Konfigurationslogik ist getestet,
aber die fertige .jar wurde noch NICHT gebaut und NICHT in Minecraft ausprobiert
(meine Umgebung kommt nicht an die Fabric-/Minecraft-Server). Das Bauen passiert bei dir bzw. bei GitHub.

## 1. Mod bauen (einmalig, eine von zwei Möglichkeiten)

**A) Auf deinem PC (Windows):** Java 21 oder neuer installieren (z. B. Adoptium Temurin), den Ordner
entpacken, `build.bat` doppelklicken. Danach liegt die Mod in `build\libs\mobkeys-1.0.0.jar`.

**B) Über GitHub (ohne Java):** Kostenloses Konto auf github.com, neues Repository anlegen, alle Dateien
dieses Ordners hochladen (auch den versteckten Ordner `.github`). Reiter "Actions" öffnen, den
Lauf "build" abwarten, unten bei "Artifacts" `mobkeys-jar` herunterladen und entpacken.

Tritt ein Fehler auf: Fehlermeldung kopieren und mir schicken, ich behebe das.

## 2. Installieren
1. Fabric Loader für 1.21.1 installieren (fabricmc.net) – falls noch nicht geschehen.
2. **Fabric API** für 1.21.1 herunterladen (modrinth.com/mod/fabric-api) – Pflicht-Abhängigkeit.
3. `mobkeys-1.0.0.jar` und die Fabric-API-Datei in den Ordner `.minecraft/mods` kopieren.

## 3. Benutzen
- Standard-Tasten: **Z, X, C, V, B, N** spawnen Slot 1–6, **G** öffnet das Menü.
- Im Menü: pro Slot Mob (Pfeile `<` `>` oder Name tippen, z. B. `creeper`) und Anzahl (1–100) einstellen,
  "Test" spawnt sofort. Rot geschriebener Name = Mob unbekannt.
- Tasten ändern: Menü → "Tasten festlegen..." oder Optionen → Steuerung → "Mob Spawn Tasten".
- Einstellungen werden automatisch gespeichert (`config/mobkeys.json`) und bleiben nach Neustart erhalten.
- Funktioniert in Einzelspieler- und LAN-Welten (auf fremden Servern nicht, dort geht Spawnen nur per Befehl).
