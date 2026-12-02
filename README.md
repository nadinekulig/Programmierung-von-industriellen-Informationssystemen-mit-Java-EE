# Like Hero To Zero

Like Hero To Zero ist eine Webanwendung zur Anzeige und Pflege weltweiter CO₂-Emissionsdaten. Der Prototyp entstand im Rahmen der Fallstudie zum Modul IPWA02-01 „Programmierung von industriellen Informationssystemen mit Java EE“ an der IU Internationalen Hochschule.

## Funktionsumfang

- **Öffentliche Startseite:** Zeigt je Land oder Gebiet den zuletzt verfügbaren Emissionswert mit Erhebungsjahr, CO₂-Ausstoß in Tonnen und Datenquelle. Die Tabelle lässt sich nach Ländernamen durchsuchen und nach Land oder Emissionswert sortieren.
- **Geschützter Verwaltungsbereich:** Nach der Anmeldung sind auch historische Datensätze zugänglich. Die Tabelle bietet zusätzlich einen Jahresfilter. Benutzer mit der Rolle `SCIENTIST` können Datensätze anlegen und bearbeiten. Die Anwendung validiert Eingaben serverseitig.

Die Anwendung verwendet Java 21, Spring Boot, Spring MVC, Spring Data JPA, Hibernate, Spring Security, Thymeleaf und MySQL. Der Maven Wrapper liegt im Projektverzeichnis.

## Lokale Einrichtung unter Windows

Voraussetzungen sind ein JDK 21, Git, ein lokaler MySQL-Server auf Port 3306 und ein MySQL-Administratorkonto zur Ersteinrichtung. Die folgenden Importschritte verwenden MySQL Workbench.

### 1. Projekt herunterladen

```powershell
git clone https://github.com/nadinekulig/Programmierung-von-industriellen-Informationssystemen-mit-Java-EE.git
cd Programmierung-von-industriellen-Informationssystemen-mit-Java-EE/like-hero-to-zero
```

### 2. Datenbank und Benutzer anlegen

Als MySQL-Administrator ausführen und den Platzhalter durch ein eigenes lokales Passwort ersetzen.

```sql
CREATE DATABASE like_hero_to_zero CHARACTER SET utf8mb4;
CREATE USER 'lhtz_app'@'localhost' IDENTIFIED BY 'DEIN_LOKALES_PASSWORT';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON like_hero_to_zero.* TO 'lhtz_app'@'localhost';
```

Die Zugangsdaten müssen zur [Anwendungskonfiguration](like-hero-to-zero/src/main/resources/application.properties) passen. In PowerShell das Datenbankpasswort für die aktuelle Sitzung setzen und die Anwendung erstmals starten.

```powershell
$env:DB_PASSWORD = Read-Host 'Passwort für lhtz_app' -MaskInput
.\mvnw.cmd spring-boot:run
```

`-MaskInput` setzt PowerShell 7.2 oder neuer voraus. Unter Windows PowerShell 5.1 kann `Read-Host 'Passwort für lhtz_app'` verwendet werden, wobei die Eingabe sichtbar ist.

Beim ersten Start legt Hibernate die Tabellen an. Sobald die Anwendung gestartet ist, kann sie mit `Strg+C` beendet werden.

### 3. Emissionsdaten importieren

In MySQL Workbench mit der Datenbank verbinden. Im Schema `like_hero_to_zero` per Rechtsklick auf die jeweilige Tabelle den **Table Data Import Wizard** öffnen. Die vorhandenen Tabellen als Ziel wählen, die CSV-Kopfzeile für die Spaltenzuordnung verwenden und UTF-8 als Dateikodierung einstellen.

| Reihenfolge | Datei im Projektverzeichnis | Zieltabelle | Spaltenzuordnung |
|---|---|---|---|
| 1 | `data/countries.csv` | `countries` | `id`, `name`, `iso_code` |
| 2 | `data/emissions.csv` | `emissions` | `country_id`, `year`, `co2_value`, `source` |

Die Länder-IDs müssen aus der CSV übernommen werden, weil die Emissionsdaten darauf verweisen. Die IDs der Emissionsdatensätze erzeugt MySQL automatisch. Der Erstimport ist für leere Tabellen vorgesehen.

```sql
USE like_hero_to_zero;
SELECT COUNT(*) AS laender_und_gebiete FROM countries; -- 220
SELECT COUNT(*) AS emissionsdatensaetze FROM emissions; -- 24109
```

### 4. Anwendung starten und optional den Verwaltungszugang einrichten

Für den öffentlichen Bereich genügt ein erneuter Start mit `.\mvnw.cmd spring-boot:run`. Die Startseite ist unter [localhost:8080](http://localhost:8080/) erreichbar.

Für den Verwaltungsbereich vor dem Start in derselben PowerShell-Sitzung zusätzlich ein Passwort für das lokale Konto `scientist` setzen.

```powershell
$env:SCIENTIST_PASSWORD = Read-Host 'Passwort für scientist' -MaskInput
.\mvnw.cmd spring-boot:run
```

Die Anwendung legt das Konto beim Start an, wenn ein Passwort gesetzt ist und der Benutzer noch fehlt. Sie speichert einen BCrypt-Hash. Bei einem vorhandenen Konto bleibt das bisherige Passwort gültig. Die Anmeldung erfolgt unter [localhost:8080/login](http://localhost:8080/login).

## Datenquelle

Die Emissionsdaten stammen aus [Annual CO₂ emissions von Our World in Data](https://ourworldindata.org/grapher/annual-co2-emissions-per-country) und basieren auf dem Global Carbon Budget. Der vorbereitete Importbestand umfasst 220 Länder und Gebiete und 24.109 Emissionsdatensätze für den Zeitraum 1750–2025. Details zu Aufbereitung, Ausschlüssen und Prüfungen stehen in der [Datendokumentation](like-hero-to-zero/data/README.md).

## Tests

Das Projekt enthält 28 Integrationsfälle für Persistenz und Service sowie einen separaten Spring-Kontexttest. Für den vollständigen Lauf wird ein unveränderter MySQL-Importbestand mit leerer Tabelle `users` benötigt. Die Persistenztests prüfen diese Ausgangszahlen. Die Tests daher auf einem frischen lokalen Datenbestand vor Einrichtung des Verwaltungskontos und vor Änderungen an den Emissionsdaten ausführen.

```powershell
Remove-Item Env:SCIENTIST_PASSWORD -ErrorAction SilentlyContinue
.\mvnw.cmd test
```

Auch für den Testlauf muss `DB_PASSWORD` in der aktuellen Sitzung gesetzt sein. Für einen manuellen Funktionstest im Browser lassen sich die öffentliche Suche und Sortierung, die Zugriffssperre für `/admin`, die Anmeldung, der Jahresfilter, das Anlegen und Bearbeiten von Datensätzen sowie die Abmeldung prüfen.

