"""Erzeugt und prüft die MySQL-CSV-Dateien aus einem OWID-ZIP-Export."""

import argparse
from collections import Counter
import csv
from decimal import Decimal, ROUND_HALF_UP
import hashlib
import io
import json
from pathlib import Path
import re
from zipfile import ZipFile


BASE = Path(__file__).resolve().parent
STEM = "annual-co2-emissions-per-country"
VALUE_COLUMN = "Annual CO₂ emissions"
COUNTRY_FIELDS = ("id", "name", "iso_code")
EMISSION_FIELDS = ("country_id", "year", "co2_value", "source")
THOUSANDTH = Decimal("0.001")
LIMIT = Decimal("1e17")


def require(condition, message):
    if not condition:
        raise ValueError(message)


def read_csv(data, fields):
    reader = csv.reader(io.StringIO(data, newline=""), strict=True)
    require(next(reader, None) == list(fields), f"Erwartete Spalten: {fields}")
    for line, row in enumerate(reader, start=2):
        require(len(row) == len(fields), f"Falsche Spaltenanzahl in Zeile {line}")
        yield row


def write_csv(path, fields, rows):
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow(fields)
        writer.writerows(rows)


def verify_exports(output, countries, emissions, allowed):
    exported_countries = list(read_csv(
        (output / "countries.csv").read_text(encoding="utf-8"), COUNTRY_FIELDS
    ))
    exported_emissions = list(read_csv(
        (output / "emissions.csv").read_text(encoding="utf-8"), EMISSION_FIELDS
    ))
    require(exported_countries == [list(row) for row in countries], "Länderexport weicht ab")
    require(exported_emissions == [list(row) for row in emissions], "Emissionsexport weicht ab")
    ids = {row[0] for row in exported_countries}
    codes = {row[2] for row in exported_countries}
    require(len(ids) == len(codes) == len(countries), "Doppelte Länder-ID oder doppelter ISO-Code")
    require(codes <= allowed, "Ungültiger ISO-Code")
    require({row[0] for row in exported_emissions} == ids, "Fehlende Fremdschlüssel oder leere Länder")
    require(len({tuple(row[:2]) for row in exported_emissions}) == len(emissions),
            "Doppelter Schlüssel (country_id, year)")
    for _, _, value, _ in exported_emissions:
        require(re.fullmatch(r"-?\d{1,17}\.\d{3}", value), f"Ungültiges DECIMAL(20,3): {value}")


def prepare(archive, output):
    codes = (BASE / "iso3166-alpha3.txt").read_text(encoding="ascii").splitlines()
    allowed = set(codes)
    require(len(codes) == len(allowed) == 249 and all(re.fullmatch("[A-Z]{3}", c) for c in codes),
            "Die ISO-Referenzliste ist unvollständig oder ungültig")
    archive_bytes = archive.read_bytes()
    with ZipFile(io.BytesIO(archive_bytes)) as package:
        require(package.testzip() is None, "ZIP-Integritätsprüfung fehlgeschlagen")
        raw_csv = package.read(f"{STEM}.csv").decode("utf-8-sig")
        metadata = json.loads(package.read(f"{STEM}.metadata.json"))
        readme = package.read("readme.md").decode("utf-8-sig")

    indicator = metadata["columns"][VALUE_COLUMN]
    source = indicator["citationShort"].strip()
    require(0 < len(source) <= 500 and indicator["unit"] == "tonnes",
            "Quellenangabe oder Maßeinheit entspricht nicht dem erwarteten Format")
    require(source in readme, "Quellenangaben in README und Metadaten weichen ab")

    fields = ("Entity", "Code", "Year", VALUE_COLUMN)
    raw_years = Counter()
    raw_keys = Counter()
    raw_entities = set()
    exclusions = Counter()
    names = {}
    observations = {}
    decimals = Counter()
    max_rounding_delta = Decimal(0)
    negative_values = 0
    zero_values = 0
    for entity, code, year_text, value_text in read_csv(raw_csv, fields):
        require(entity.strip() and re.fullmatch(r"[0-9]{4}", year_text), "Fehlender Name oder ungültiges Jahr")
        year = int(year_text)
        raw_entities.add(entity)
        raw_years[year] += 1
        raw_keys[entity, year] += 1
        value = Decimal(value_text)
        require(value.is_finite(), f"Ungültiger Messwert für {entity} ({year})")
        negative_values += value < 0
        zero_values += value == 0
        if code not in allowed:
            reason = "Code fehlt" if not code else "Code nicht offiziell nach ISO 3166-1 Alpha-3 zugeteilt"
            exclusions[entity, code, reason] += 1
            continue
        require(len(entity) <= 100, f"Ländername zu lang: {entity}")
        require(names.setdefault(code, entity) == entity, f"Mehrere Namen für {code}")
        key = (code, year)
        require(key not in observations, f"Doppelter Schlüssel {key}")
        require(abs(value) < LIMIT, f"DECIMAL(20,3)-Überlauf für {key}")
        rounded = value.quantize(THOUSANDTH, rounding=ROUND_HALF_UP)
        require(abs(rounded) < LIMIT, f"DECIMAL(20,3)-Überlauf nach Rundung für {key}")
        decimals["max_scale"] = max(decimals["max_scale"], -value.as_tuple().exponent)
        decimals["changed"] += rounded != value
        max_rounding_delta = max(max_rounding_delta, abs(value - rounded))
        observations[key] = format(rounded, "f")

    require(observations, "Keine Emissionsdaten nach ISO-Filter")
    require(sum(raw_years.values()) == len(observations) + exclusions.total(), "Zeilenbilanz stimmt nicht")
    ids = {code: str(index) for index, code in enumerate(sorted(names), 1)}
    countries = [(ids[code], names[code], code) for code in ids]
    emissions = [
        (ids[code], str(year), value, source)
        for (code, year), value in sorted(observations.items())
    ]
    missing_codes = sum(count for (_, code, _), count in exclusions.items() if not code)
    output.mkdir(parents=True, exist_ok=True)
    write_csv(output / "countries.csv", COUNTRY_FIELDS, countries)
    write_csv(output / "emissions.csv", EMISSION_FIELDS, emissions)
    write_csv(output / "ausschluesse.csv", ("entity", "code", "grund", "anzahl"),
              [(*key, count) for key, count in sorted(exclusions.items())])
    verify_exports(output, countries, emissions, allowed)
    years = [year for _, year in observations]
    low, high = min(years), max(years)
    report = {
        "sha256": hashlib.sha256(archive_bytes).hexdigest(),
        "original_zeilen": raw_years.total(),
        "original_entitaeten": len(raw_entities),
        "original_zeitraum": [min(raw_years), max(raw_years)],
        "original_doppelte_entity_jahr_schluessel": sum(count > 1 for count in raw_keys.values()),
        "original_negative_werte": negative_values,
        "original_zeilen_mit_wert_null_tonnen": zero_values,
        "laender_und_gebiete": len(countries),
        "emissionszeilen": len(emissions),
        "emissionszeitraum": [low, high],
        "ausgeschlossene_zeilen": exclusions.total(),
        "ausgeschlossene_entitaeten": len({entity for entity, _, _ in exclusions}),
        "zeilen_ohne_code": missing_codes,
        "zeilen_mit_nicht_iso_code": exclusions.total() - missing_codes,
        "max_original_nachkommastellen_exportierter_werte": decimals["max_scale"],
        "durch_rundung_veraenderte_werte": decimals["changed"],
        "max_rundungsdifferenz_tonnen": str(max_rounding_delta),
        "min_max_exportierter_wert_tonnen": [
            str(min(map(Decimal, observations.values()))),
            str(max(map(Decimal, observations.values()))),
        ],
        "fremdschluessel_eindeutigkeit_und_decimal": "geprüft",
        "metadaten": {
            "titel": metadata["chart"]["title"],
            "quelle": source,
            "originalquelle": indicator["citationLong"],
            "einheit": indicator["unit"],
            "indikator_id": indicator["owidVariableId"],
            "aktualisiert": indicator["lastUpdated"],
            "heruntergeladen": metadata["dateDownloaded"],
            "aktive_filter": metadata["activeFilters"],
        },
    }
    (output / "pruefbericht.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n"
    )


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("zip", type=Path, help="OWID-Originalarchiv")
    parser.add_argument("--output", type=Path, default=BASE, help="Zielordner")
    args = parser.parse_args()
    prepare(args.zip, args.output)
