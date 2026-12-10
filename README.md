# UltraRes (Minecraft 1.20.1 Fabric – Sodium-kompatibel)

Erhöht die interne Render-Auflösung (Supersampling / SSAA) von **0.25x bis 4.0x** und zeigt live an, wie viele Pixel gerendert werden. Drücke im Spiel **`K`**, um das Menü zu öffnen.

## So bekommst du die fertige `.jar`-Datei (2 einfache Wege)

### Weg 1: Ohne Programme zu installieren (über GitHub Actions – empfohlen)
1. Erstelle ein kostenloses Repository auf [github.com](https://github.com).
2. Entpacke diese ZIP-Datei und lade alle Dateien (inkl. des versteckten Ordners `.github`) in das Repository hoch.
3. Öffne im Repository den Tab **Actions** -> klicke auf den laufenden/fertigen **Build UltraRes Mod**-Durchlauf.
4. Lade ganz unten unter **Artifacts** die Datei `ultrares-1.20.1-jar` herunter, entpacke sie und kopiere `ultrares-1.20.1-1.0.0.jar` in deinen `.minecraft/mods`-Ordner.

### Weg 2: Direkt auf deinem PC (mit IntelliJ IDEA oder Gradle)
1. Entpacke diese ZIP-Datei.
2. **Mit IntelliJ IDEA:** Öffne den entpackten Ordner -> IntelliJ lädt Gradle automatisch -> öffne rechts das **Gradle**-Panel -> doppelklicke auf `Tasks -> build -> build`.
3. **Oder per Terminal (mit Java 17 & Gradle 8.8+):** Führe im Ordner `gradle build` aus.
4. Die fertige Mod liegt danach unter `build/libs/ultrares-1.20.1-1.0.0.jar` (nicht die `-sources.jar` nehmen).

## Installation in Minecraft
Kopiere folgende Dateien in `.minecraft/mods`:
- `ultrares-1.20.1-1.0.0.jar`
- **Fabric API** für 1.20.1
- **Sodium** für 1.20.1
- *(Optional für echte 3D-Oberflächentiefe)* **Iris Shaders** + PBR/POM-Shader & 256x–1024x Resource-Pack
