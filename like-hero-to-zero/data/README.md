# 3.1.9 – CO₂-Daten für MySQL aufbereiten

Geprüft wurde der hochgeladene OWID-Export `annual-co2-emissions-per-country(1).zip` anhand seiner Original-CSV, der zugehörigen Metadaten-JSON und der enthaltenen `readme.md`. Der Export enthält 30.219 Beobachtungen für 252 geografische Einheiten von 1750 bis 2025. Die SHA-256-Prüfsumme des Archivs steht im [Prüfbericht](pruefbericht.json).

## Ergebnis

| Datei | Spalten | Datenzeilen |
|---|---|---:|
| [countries.csv](countries.csv) | `id,name,iso_code` | 220 |
| [emissions.csv](emissions.csv) | `country_id,year,co2_value,source` | 24.109 |
| [ausschluesse.csv](ausschluesse.csv) | `entity,code,grund,anzahl` | 32 |

Die Ausschlussliste enthält je eine Zeile pro ausgeschlossener Einheit. Insgesamt entfielen 6.110 Originalzeilen, davon 3.330 mit leerem Code und 2.780 mit einem nicht offiziell zugeteilten Code. Dazu gehören Welt-, Regions- und Einkommensaggregate, internationale Luft- und Schifffahrt, die separat geführten Reihen zu den kuwaitischen Ölbränden und den Ryūkyū-Inseln sowie Kosovo mit `OWID_KOS`. ISO-kodierte Gebiete wie Aruba und Anguilla sind enthalten. Maßgeblich war die exakte Übereinstimmung des OWID-Codes mit der mitgelieferten Liste der 249 offiziell zugeteilten ISO-3166-1-Alpha-3-Codes. Die Liste wurde aus `Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA3)` in OpenJDK 21.0.13.1 erzeugt und eingefroren. [ISO 3166 – Country Codes](https://www.iso.org/iso-3166-country-codes.html)

## Quelle und Messgröße

Die Emissionswerte geben territoriale CO₂-Emissionen aus fossilen Brennstoffen und Industrie in Tonnen an. Landnutzungsänderungen sind laut Metadaten ausgenommen. Die Metadaten nennen Global Carbon Budget v11 als Originaldaten, den 10.11.2026 als Aktualisierungsdatum und den 25.11.2026 als Download-Datum. Für `source` wird die Kurzangabe aus der mitgelieferten Metadaten-JSON verwendet. Der generische Filterhinweis in der Paket-README nennt keine konkreten Filter. Das Feld `activeFilters` in der JSON ist leer. [OWID-Diagramm](https://ourworldindata.org/grapher/annual-co2-emissions-per-country)

## Prüfungen und Dateiformat

- Jede `country_id` verweist auf eine Länder-ID. Die Länder-IDs, ISO-Codes und Paare `(country_id, year)` sind jeweils eindeutig. Auch die Originalpaare `(Entity, Year)` sind eindeutig.
- Die IDs beginnen bei 1 und werden alphabetisch nach ISO-Code vergeben. Die Ländernamen stammen unverändert aus `Entity`. Die Emissionszeilen sind nach Land-ID und Jahr sortiert. Der Zeitraum im Export beträgt weiterhin 1750 bis 2025.
- Alle Werte passen in `DECIMAL(20,3)`. Das Skript rechnet mit exakten Dezimalzahlen und rundet kaufmännisch auf drei Nachkommastellen. Dadurch ändern sich 25 Werte um höchstens 0,0005 Tonnen. Der Wertebereich reicht von 0,000 bis 12.417.493.000,000 Tonnen.
- Beide Importdateien verwenden UTF-8 ohne BOM, Komma als Feldtrenner, doppelte Anführungszeichen bei Bedarf, LF-Zeilenenden und einen Dezimalpunkt. Die maximale Feldlänge für `name` und `source` wurde gegen das vorhandene Modell geprüft. Die Datenprüfung erfolgte anhand der CSV-Dateien. Ein MySQL-Import war nicht Teil dieses Schritts.

## Reproduktion

Mit Python 3.10 oder neuer und der mitgelieferten ISO-Liste im Skriptordner den folgenden Befehl ausführen. Für denselben ZIP-Inhalt entstehen identische Ausgabedateien. Ohne `--output` schreibt das Skript in seinen eigenen Ordner.

```powershell
python .\prepare.py "C:\Pfad\annual-co2-emissions-per-country(1).zip" --output .\reproduziert
```
