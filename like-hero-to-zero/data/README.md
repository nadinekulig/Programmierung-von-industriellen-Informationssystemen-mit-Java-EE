# Datengrundlage

Für die Webanwendung „Like Hero To Zero“ wurde der Datensatz [Annual CO₂ emissions](https://ourworldindata.org/grapher/annual-co2-emissions-per-country) von Our World in Data verwendet.

Die Daten basieren auf dem Global Carbon Budget 2026 und enthalten jährliche CO₂-Emissionen aus fossilen Brennstoffen und industriellen Prozessen in Tonnen.

## Datenaufbereitung

Der ursprüngliche Datensatz wurde für den Import in die MySQL-Datenbank aufbereitet. Dabei wurden folgende Schritte durchgeführt:

- Ausschluss von Einträgen ohne gültigen ISO-3166-1-Alpha-3-Code
- Ausschluss regionaler und globaler Aggregate
- Prüfung auf fehlende Werte und Duplikate
- Aufteilung in Länder- und Emissionsdaten
- Anpassung der Emissionswerte an das verwendete Datenbankformat

## Ergebnis

| Merkmal | Anzahl |
|---|---:|
| Ursprüngliche Datensätze | 30.219 |
| Übernommene Emissionsdatensätze | 24.109 |
| Ausgeschlossene Datensätze | 6.110 |
| Länder und Gebiete | 220 |
| Zeitraum | 1750–2025 |

## Dateien

| Datei | Inhalt |
|---|---|
| `countries.csv` | Aufbereitete Länderdaten |
| `emissions.csv` | Aufbereitete Emissionsdaten |
| `ausschluesse.csv` | Übersicht ausgeschlossener Einheiten |
| `iso3166-alpha3.txt` | Verwendete ISO-Ländercodes |
| `prepare.py` | Skript zur Datenaufbereitung |
| `pruefbericht.json` | Ergebnisse der Datenprüfung |

Der ursprüngliche Datensatz befindet sich ebenfalls in diesem Verzeichnis.

## Reproduzierbarkeit

Die Datenaufbereitung kann mithilfe des Python-Skripts `prepare.py` erneut durchgeführt werden. Voraussetzung ist Python 3.10 oder neuer.

## Quelle

Our World in Data (2026): Annual CO₂ emissions.

https://ourworldindata.org/grapher/annual-co2-emissions-per-country

Abrufdatum: 25.11.2026.