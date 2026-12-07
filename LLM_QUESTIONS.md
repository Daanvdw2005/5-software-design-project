# LLM Questions Logbook

Volgens de richtlijnen van het vak houden we hier bij **waarom, wanneer en waar** we generatieve AI hebben gebruikt (enkel voor het begrijpen van design patterns, planning, structuur en debugging).

| Datum | Wie | Waarvoor / Vraag | Waar toegepast | Inzichten / Aangepast door ons |
| --- | --- | --- | --- | --- |
| 2026-11-26 | Team | Projectplan nagekeken tegenover de functionele en niet-functionele eisen (ontbrekende `GameType`, `Player`-velden, UML-eisen, `ScoringStrategy`-signature) | `docs/PROJECTPLAN.md` | Weekplanning, interface-afspraken en checklist aangepast |
| 2026-12-07 | Daan | Gevraagd hoe MVC zou werken in ons project (Repository als model dat views verwittigt, controller, view) | `repository/Repository.java`, `repository/RepositoryEvent.java` | Enum en opzet zelf geschreven; AI heeft in `Repository` de structuur opgeruimd, de Observer-methodes ingevuld en de `fire`-oproepen toegevoegd. Nagelezen en begrepen. |
