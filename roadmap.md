# MyMealApp – Roadmap

Stand: 12.11.2026 · Kotlin, Jetpack Compose, Room · Paket `de.nikki.mymealapp` · Datenbank-Version 2

**So nutzen wir die Roadmap:** Zu Beginn eines Chats sagen, an welchem Punkt wir sind. Wenn ein Punkt fertig ist, Bescheid geben, dann hake ich ihn hier ab. Die Reihenfolge ist so gewählt, dass nichts, was später kommt, Vorheriges wieder umwirft.

---

## ✅ Erledigt

- [x] Projekt, Room-Datenbank, Navigation mit Leiste unten (Plan, Einkauf, Rezepte, Artikel)
- [x] Rezepte: anlegen, bearbeiten, kopieren, löschen; Mengen pro Person gespeichert, Personenzähler zum Umrechnen; doppelte Namen werden abgefangen
- [x] Artikel-Übersicht mit Abteilungen, korrigierbar; Vorschläge beim Tippen
- [x] Datenmodell Hauptgericht / Beilage / Soßen-Schalter, Komplettgerichte, „Passt gut zu“ mit ★
- [x] Wochenplan Mittag/Abend mit Personenzahl und Notizen
- [x] Zutatenrechnung für die Woche (Einheiten umrechnen, runden, nach Abteilungen sortiert) mit Unit-Tests
- [x] Erinnerungen Wochenplanung + Einkauf (Tag/Uhrzeit frei wählbar, einzeln abschaltbar), Einstellungen über ⚙️ auf allen Hauptbildschirmen
- [x] **Datenbank-Migrationen eingeführt** (02.11.2026)
  - Schema-Export aktiv, `app/schemas/` liegt im Git (1.json, 2.json)
  - Migration 1 → 2: Spalte `category` (Standard „Sonstiges“) + eindeutiger Index auf Rezeptnamen; läuft ohne Datenverlust
  - Rezept-Kategorien mit Ober-/Unterkategorie: Oberkategorien (`RecipeGroup`) nur im Code, in der Datenbank steht nur die Unterkategorie (`RecipeCategory`)
  - Ab jetzt: nie mehr deinstallieren, jede Tabellenänderung bekommt eine Migration
- [x] **Migrationstest** (12.11.2026)
  - `MigrationTest.kt` in `androidTest` mit `MigrationTestHelper` prüft 1 → 2: Daten bleiben erhalten, Kategorie wird „Sonstiges“, doppelte Namen werden eindeutig; Gegenprobe erfolgreich
  - Schemas als Test-Assets eingebunden (`sourceSets` → `androidTest` → `assets`)
  - `kotlinx-serialization-json` 1.8.1 als `implementation` in der App: room-testing braucht 1.8.1, die App hatte über Lifecycle nur 1.7.3, und der Test muss die Version der App nehmen
  - **Zu jeder neuen Migration gehört ein neuer Test in diese Datei.**
- [x] **Einkaufswoche ab dem Einkaufstag** (12.11.2026)
  - Plan **und** Einkauf beginnen am eingestellten Einkaufstag (z. B. Do–Mi), damit Geplantes und Eingekauftes zusammenpassen
  - „Aktuelle Woche“ = die Woche, in der heute liegt; am Tag vor dem Einkaufstag (Planungstag) schon die kommende
  - `planningWeekStart(shoppingDay)` in `domain/WeekUtils.kt` mit `WeekUtilsTest`; gemeinsamer `WeekNavigator` (merkt nur den Abstand zur aktuellen Woche, passt sich bei geänderter Einstellung sofort an)
  - Wochenanzeige „Do. 12.11. – Mi. 18.11.“ statt Kalenderwoche; Hinweis beim Einkaufstag in den Einstellungen
  - Keine Datenbank-Änderung nötig (Plan speichert echte Daten)
- [x] **Texte in `strings.xml` ausgelagert** (12.11.2026)
  - Alle sichtbaren Texte in `res/values/strings.xml`, Benennung `bildschirm_zweck` (z. B. `shopping_title`), gemeinsame Knöpfe als `action_*`
  - Enums: `RecipeGroup`/`RecipeCategory`/`ReminderType` speichern `@StringRes`-Nummern; `MeasureUnit.label()`, `Category.label()`, `RecipeCategory.fullLabel()` sind `@Composable` in `Common.kt`; `SelectDropdown.optionText` ist `@Composable`
  - Mehrzahl über `plurals` (`pluralStringResource`); außerhalb von Composables `context.getString(...)` (Benachrichtigungen, „(Kopie)“ im ViewModel)
  - Zahlen über `NumberFormat`, Datumsformate mit `Locale.getDefault()`
  - Regeln: Schlüssel/IDs (`key`, `CHANNEL_ID`, Enum-Namen) nie übersetzen; in XML `&amp;` statt `&`, `\'` für Apostroph, keine Leerzeichen am Anfang/Ende; Sprachversionen über Ordner (`values-en/strings.xml`), nicht über Dateinamen
  - Nebenbei behoben: Benachrichtigungen kamen auf Android 8–12 nie an (Versionsprüfung in `hasNotificationPermission` fehlte); leere Plan-Plätze zeigten nie „-“
  - Hinweis Git: Die GitHub-Verbindung heißt im lokalen Projekt `main` (nicht `origin`). Beim Pull also `main/studio` wählen, nicht `main/main` – oder einfach **Git → Update Project** (Strg + T)
- [x] **Eigenes Theme eingebaut** (11.11.2026, Teil von Punkt 14)
  - Export aus dem Material Theme Builder, „Color match“ aus (weiche Container)
  - Farben: Blau `#246488` als Primary, Secondary identisch (bewusst Ton in Ton), Tertiary `#126682` (kaum unterscheidbar, später ggf. Richtung Petrol `#006A63` schieben)
  - Schriften als Downloadable Fonts: Delicious Handrawn für `display`/`headline` (Seitentitel), Caudex für Text
  - `dynamicColor = false`, Funktion heißt weiter `MyMealAppTheme`

### Festgelegte Rezept-Kategorien

| Oberkategorie | Unterkategorien |
|---|---|
| Fleischgerichte | Rind, Schwein, Geflügel, Lamm, Wild, Hackfleisch |
| Fischgerichte | – |
| Backware | – |
| Kartoffelgerichte | – |
| Nudelgerichte | Spaghetti, Kurze Nudeln, Bandnudeln, Gefüllte Nudeln, Spätzle & Schupfnudeln |
| Reisgerichte | – |
| Suppen & Eintöpfe | – |
| Auflauf | – |
| Veggie / Vegan | Vegetarisch, Vegan |
| Gemüse | – |
| Salate | – |
| Sonstiges | – |

Gelten für Hauptgerichte und Beilagen gleichermaßen. Neue Unterkategorien jederzeit ergänzbar (z. B. nach Vorschlägen von Testern); Oberkategorien und Anzeigenamen frei änderbar. Interne Namen der Unterkategorien umbenennen/löschen braucht eine Migration.

### Festgelegte Design-Entscheidungen (12.11.2026)

- **Keine Bilder** bei Rezepten und im Plan – Pflege wäre zu aufwendig (User müsste selbst Fotos suchen). Unterscheidung höchstens über Kategorie-Icon oder -Farbe.
- **Wochenplan = Tagesleiste + Akkordeon** (vorläufig – wirkt noch etwas voll, wird überarbeitet, sobald es bessere Ideen gibt). Details in Punkt 9a.
- **Vorschlag-Knopf (Glühbirne)** bei freien Mahlzeiten ist eingeplant; Funktion dahinter kommt mit „Abwechslungs-Vorschläge“ (Phase 6). Bis dahin ausblenden oder weglassen.
- Entwürfe liegen auf der Design-Spielwiese (Claude-Artefakt „MyMealApp – Design-Spielwiese“, Seite „Mein Theme“): Bausteine-Blatt mit allen Farbrollen und Schriftstilen, Screens Plan/Einkauf/Rezepte/Artikel, Plan-Varianten A–C und die Kombination B + C.

---

## Phase 1 – Fundament absichern
*Jetzt erledigen, solange es noch billig ist.*

- [x] **1. Migrationstest schreiben** – erledigt 12.11.2026, siehe oben
- [x] **2. Einkaufswoche ab dem Einkaufstag** – erledigt 12.11.2026, siehe oben
- [x] **3. Texte in `strings.xml` auslagern** – erledigt 12.11.2026, siehe oben

**✅ Phase 1 abgeschlossen (12.11.2026).** Nächster Schritt: Punkt 4, abhakbarer Einkaufszettel.

## Phase 2 – Einkaufen und Vorrat (Kernidee fertigstellen)

- [ ] **4. Abhakbarer Einkaufszettel**
  - ⚠️ Mit der dafür nötigen Migration (Version 3) auch `RecipeCategory.Reis` → `REIS` korrigieren: `UPDATE recipes SET category = 'REIS' WHERE category = 'Reis'` + Test. Vorher **nicht** umbenennen, sonst Absturz beim Lesen bestehender Rezepte
  - Berechnete Liste wird als Zettel übernommen (gespeichert, übersteht App-Neustart)
  - Abhaken im Laden, eigene Artikel ergänzen (z. B. „Klopapier“)
  - Stückzahlen auf dem Zettel aufrunden (6,67 Zwiebel → 7)
  - Soßen-Hinweise („Mo mit Soße“) bleiben als Erinnerung sichtbar
- [ ] **5. Artikel robuster machen**
  - Groß-/Kleinschreibung und Leerzeichen beim Wiedererkennen ignorieren
  - „Artikel zusammenführen“ in der Artikel-Übersicht (Zwiebel + Zwiebeln → ein Artikel, Rezepte werden umgehängt)
  - Regel für gleiche Artikel in verschiedenen Einheiten festlegen, dabei Einheit **„Dose“** ergänzen
- [ ] **6. Grundvorrat**
  - Einfach halten: Artikel als „immer da“ markieren (Salz, Öl, Gewürze), bis sie als leer markiert werden
  - Grundvorrat-Artikel fehlen auf dem Zettel bzw. erscheinen als „prüfen“
  - Abgehakte Einkäufe wandern automatisch in den Vorrat
  - Erst danach entscheiden, ob echte Mengen im Vorrat nötig sind

## Phase 3 – Daten sichern und befüllen

- [ ] **7. Export/Import als JSON-Datei**
  - Datensicherung bei Handywechsel, Rezepte teilen
- [ ] **8. Vorgespeicherte Rezepte**
  - Beispielrezepte (`claude/beispielrezepte.md`) im Export-Format mitliefern, beim ersten Start importieren

## Phase 4 – Design und Bedienung

- [ ] **9. Rezeptliste komplett umbauen**
  - Schalter oben: Hauptgerichte ↔ Beilagen
  - Zuerst nur Karten der Kategorien, darin die Rezepte alphabetisch
  - Rezeptkarte neu gestalten: die kommagetrennte Zeile („Kategorie, Hauptgericht, mit Soße“) fällt weg; Kategorie steht nicht mehr in der Karte, weil sie sich aus der Gruppierung ergibt
- [ ] **9a. Wochenplan neu gestalten (Tagesleiste + Akkordeon)**
  - Oben fest stehend: Titel, Wochenwechsel (‹ Diese Woche · Datum ›), Tagesleiste mit 7 Tagen
  - Unter jedem Tag zwei Punkte für Mittag/Abend: gefüllt = geplant, leerer Kreis = Lücke; heute mit Ring markiert
  - Darunter die ganze Woche als Akkordeon: Tageszeile mit Kürzel + Datum, Kurzfassung („Gulasch · Reste“ bzw. „noch nichts geplant“), Pfeil
  - Aufgeklappt: pro geplanter Mahlzeit eine Karte (Mittag/Abend, Gericht, „+ Beilage · mit Soße · Personen“, ⋯-Menü); freie Mahlzeit gestrichelt mit Knöpfen Vorschlag (Glühbirne) und Planen (+)
  - Tippen in der Leiste springt zum Tag und klappt ihn auf; beim Start ist heute offen; immer nur ein Tag offen
  - Umsetzung: Leiste als `stickyHeader` einer `LazyColumn`, offener Tag im ViewModel, `AnimatedVisibility` zum Aufklappen, `animateScrollToItem` beim Tippen auf die Leiste
- [ ] **10. Artikelliste** als Karten nach Abteilung
- [ ] **11. Neues Rezept:** nach dem Speichern direkt zum Zutaten-Hinzufügen statt zurück in die Liste
- [ ] **12. Leere Zustände und erster Start:** Hinweise, wenn noch nichts geplant ist; kurze Einführung
- [ ] **13. Akku-Hinweis in den Einstellungen:** „Akku-Optimierung deaktivieren, falls Erinnerungen nicht ankommen“
- [ ] **14. App-Icon und Feinschliff Theme** (Farben und Schriften sind eingebaut, siehe Erledigt)
  - App-Icon gestalten
  - `Type.kt`: `titleMedium`/`titleSmall` auf Caudex Fett (Kartentitel ohne Handschrift); Caudex dafür mit Normal + Bold laden; `titleLarge` je nach Topbar entscheiden
  - Fest eingetragene Farben im Code (`Color(…)`, `Color.White`) durch `MaterialTheme.colorScheme.*` ersetzen
  - Dunkelmodus auf allen Screens prüfen

## Phase 5 – Veröffentlichung (geschlossener Test → Play Store)

- [ ] **15. Release-Build:** Release-Keystore erstellen und doppelt sichern, Play App Signing
  - Schriften als Dateien in `res/font` mitliefern statt Downloadable Fonts – sonst fallen Geräte ohne Google-Dienste (z. B. Huawei) still auf die Standardschrift zurück
- [ ] **16. Pflichtangaben:** Datenschutzerklärung, Formular „Datensicherheit“, Store-Beschreibung, Screenshots
- [ ] **17. Lizenz fürs GitHub-Repo entscheiden** (z. B. MIT oder Apache 2.0)
- [ ] **18. Geschlossener Test:** mindestens 12 Tester, 14 Tage am Stück (Pflicht für neue private Entwicklerkonten) – Tester frühzeitig suchen
  - Erinnerungen auf fremden Geräten testen (v. a. Xiaomi, Huawei, Samsung)
- [ ] **19. Produktion freischalten**

## Phase 6 – Nach der Veröffentlichung (Nice-to-have)

Grob nach Nutzen sortiert, Reihenfolge flexibel:

- [ ] Rezept-Import per Link (JSON-LD, z. B. Chefkoch) – größter Brocken, weil Zutatentexte in Artikel übersetzt werden müssen
- [ ] Vorschläge aus dem Vorrat („Damit kannst du kochen“)
- [ ] Reste-Planung (Abendessen für 2, Rest am nächsten Mittag)
- [ ] Gerichte innerhalb der Woche verschieben/tauschen
- [ ] Lieblingsgerichte und Abwechslungs-Vorschläge – füllt den Vorschlag-Knopf (Glühbirne) im Wochenplan
- [ ] Tags für Rezepte (mehrere pro Rezept, z. B. „Geflügel“ + „Auflauf“), falls eine Kategorie pro Rezept nicht reicht
- [ ] Mindesthaltbarkeit im Vorrat („Sahne läuft Do ab“)
- [ ] Packungsgrößen („brauchst 200 g, gibt es als 500 g“)
- [ ] Englische Übersetzung
- [ ] Angebote / günstig einkaufen, Wochenbudget
