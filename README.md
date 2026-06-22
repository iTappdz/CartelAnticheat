# CartelAntiCheat

Custom Anticheat Plugin für **CartelSMP**
Autor: **iTappdz** | Minecraft: **Paper/Purpur 1.21.x** | Java: **21**

---

## ⚠️ Wichtig: Diese .jar wurde NICHT automatisch mitgeliefert

Der gesamte Code wurde geschrieben und manuell auf Konsistenz geprüft
(alle Methodenaufrufe zwischen den ~29 Java-Dateien wurden Zeile für Zeile
gegengeprüft). Die Umgebung, in der dieses Projekt erstellt wurde, hatte
**keinen Internetzugang**, weshalb die Paper-API-Abhängigkeit nicht
heruntergeladen und das Projekt nicht tatsächlich kompiliert werden konnte.

Das bedeutet: Es ist möglich (aber unwahrscheinlich, da gründlich geprüft),
dass beim ersten Kompilieren noch 1-2 kleine Fehler auftauchen
(z.B. eine leicht andere Methodensignatur in der Paper-API als angenommen).
Falls das passiert: Kopiere mir einfach die exakte Fehlermeldung aus der
Konsole, dann fixe ich das sofort.

---

## Kompilieren (du brauchst nur Java + Maven)

### 1. Voraussetzungen installieren

**Java 21 (JDK, nicht nur JRE):**
- Windows: https://adoptium.net/de/temurin/releases/?version=21
- Linux: `sudo apt install openjdk-21-jdk`

**Maven:**
- Windows: https://maven.apache.org/download.cgi (ZIP entpacken, `bin`-Ordner zu PATH hinzufügen)
- Linux: `sudo apt install maven`

Prüfen ob beides installiert ist:
```
java -version
mvn -version
```

### 2. Projekt kompilieren

Im Projektordner (wo `pom.xml` liegt) folgenden Befehl ausführen:

```
mvn clean package
```

Maven lädt automatisch die Paper-API aus dem offiziellen PaperMC-Repository
herunter (deshalb brauchst du hier Internetzugang) und baut die fertige `.jar`.

Die fertige Datei liegt danach unter:

```
target/CartelAntiCheat-1.0.0.jar
```

### 3. Installieren

1. `CartelAntiCheat-1.0.0.jar` in den `plugins`-Ordner deines Servers kopieren
2. Server neu starten (oder `/reload` falls dein Setup das erlaubt – Neustart ist sicherer)
3. Es wird automatisch eine `config.yml` unter `plugins/CartelAntiCheat/` erstellt
   – dein Discord-Webhook ist dort bereits eingetragen

---

## Wichtige Hinweise

### Vor dem produktiven Einsatz: TESTEN

Ich empfehle dringend, das Plugin zuerst auf einem **Test-Server** mit
mehreren echten Spielern (nicht nur dir allein) laufen zu lassen, bevor
es auf CartelSMP scharfgeschaltet wird. Anticheat-Systeme erzeugen so gut
wie immer anfangs False Positives, die über die Schwellenwerte in der
`config.yml` (`vl-threshold`, `tolerance`, etc.) nachjustiert werden müssen.
Das ist normal – das macht auch Vulcan, Grim und jedes andere Anticheat so.

### Discord Webhook Sicherheit

Du hattest mir die Webhook-URL im Chat geschickt. Webhook-URLs sind wie
Passwörter – wer sie hat, kann Nachrichten in deinen Channel posten.
Ich empfehle, die URL nach dem ersten Funktionstest in Discord einmal
zu regenerieren (Servereinstellungen → Integrationen → Webhooks → Neue
URL generieren) und nur die neue URL in der `config.yml` einzutragen.

### Was NICHT zuverlässig erkannt werden kann

- **ESP** (durch Wände sehen) ist eine reine Client-Rendering-Funktion,
  der Server sieht davon nichts. Das Plugin erkennt nur den
  *Verhaltens-Indikator* (Tracking unsichtbarer Spieler), das ist ein
  weicheres Signal als die anderen Checks.
- **Freecam** selbst ist ebenfalls unsichtbar für den Server. Erkannt wird
  Noclip (Bewegung durch Blöcke) und Bewegung trotz Staff-Freeze
  (`/cac freeze <spieler>`), was der zuverlässigste indirekte Hinweis ist.
- **Client-Brand-Check** (erkennt z.B. "wurst", "impact" als Client-Namen)
  ist leicht von absichtlich modifizierten Clients umgehbar – er fängt
  nur unvorsichtig konfigurierte Cheat-Clients.

Das ist keine Einschränkung dieses Plugins speziell, sondern eine
technische Grenze von serverseitigem Anticheat generell – auch Vulcan
und Grim haben exakt dieselben Grenzen.

---

## Commands

| Befehl | Beschreibung | Permission |
|---|---|---|
| `/cac reload` | Config neu laden | `cartelanticheat.command` |
| `/cac vl <spieler>` | Violation-Level eines Spielers anzeigen | `cartelanticheat.command` |
| `/cac exempt <spieler>` | Spieler von Checks befreien (Toggle) | `cartelanticheat.command` |
| `/cac freeze <spieler>` | Spieler für Untersuchung einfrieren (Toggle) | `cartelanticheat.command` |
| `/cac version` | Plugin-Version anzeigen | jeder |

Permission für Staff-Alerts: `cartelanticheat.alerts`
Permission für Check-Bypass (z.B. für dich als Admin): `cartelanticheat.bypass`

---

## Konfiguration anpassen

Alle Schwellenwerte, die Ban-Message, die Discord-Links und der Webhook
befinden sich in `plugins/CartelAntiCheat/config.yml`. Nach Änderungen
reicht `/cac reload`.
