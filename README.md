# Like Hero To Zero

Fallstudie im Modul IPWA02-01 - Programmierung von industriellen Informationssystemen mit Java EE
an der IU University of Applied Sciences.

## Projektbeschreibung

Like Hero To Zero ist eine Webanwendung zur Anzeige und Verwaltung weltweiter CO₂-Emissionsdaten.

Besucher können ohne Anmeldung die zuletzt verfügbaren Emissionswerte verschiedener Länder einsehen.
Registrierte Wissenschaftler können über einen geschützten Verwaltungsbereich neue Datensätze hinzufügen
und bestehende Datensätze bearbeiten.

## Funktionen

- Öffentliche Anzeige aktueller Emissionsdaten
- Suche nach Ländern
- Sortierung der Emissionsdaten
- Anmeldung und Abmeldung
- Geschützter Verwaltungsbereich
- Filterung nach Erhebungsjahr
- Hinzufügen und Bearbeiten von Datensätzen
- Validierung von Formulareingaben
- Responsive Darstellung

## Verwendete Technologien

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Tyhmeleaf
- MySQL
- Maven
- HTML und CSS

## Voraussetzungen

- Java Developtment Kit (JDK) 21
- MySQL Server
- Git

## Installation und Ausführung

1. Repository klonen.
2. Das Projektverzeichnis "like-hero-to-zero" öffnen.
3. Die MySQL-Datenbank "like_hero_to_zero" anlegen.
4. Den Datenbankbenutzer entsprechend der "application.properties" konfigurieren.
5. Das Datenbankpasswort als Umgebungsvariable 'DB_PASSWORD' hinterlegen.
6. Die Anwendung über den Maven Wrapper starten.

Unter Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Die Anwendung ist anschließend unter folgender Adresse erreichbar:

http://localhost:8080

Die vorbereiteten Emissionsdaten befinden sich im Verzeichnis 'data'.
Weitere Informationen zur Datenaufbereitung sind in der dortigen README enthalten.

Für den Zugang zum Verwaltungsbereich wird ein Benutzerkonto in der Datenbank benötigt.

## Datenquelle

Die Emissionsdaten stammen von Our World in Data und basieren auf dem Global Carbon Budget.

https://ourworldindata.org/grapher/annual-co2-emissions-per-country

## Tests

Die Persistenz- und Service-Schicht wurden durch Integrationstests überprüft. Zusätzlich wurden die Funktionen der 
Webanwendung manuell im Browser getestet.

## Projektstatus

Abgeschlossener Prototyp im Rahmen einer universitären Fallstudie.
