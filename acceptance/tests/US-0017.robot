*** Settings ***
Documentation     Akzeptanztests zu US-0017 (Freigabe deployt automatisch nach Produktion).
...               AC-3 und AC-6 sind offen (UNKNOWN) und nicht abgeleitet.
Resource          ../keywords/freigabe.resource

*** Test Cases ***
US-0017 AC-1: Nach der Freigabe erzeugt render ein Dokument
    Eine Vorlage ist eingereicht
    Der Reviewer gibt die Vorlage frei
    Render erzeugt unter dem Namen der Vorlage ein Dokument

US-0017 AC-2: Das Dokument entspricht der freigegebenen Fassung
    Eine Vorlage ist eingereicht
    Der Reviewer gibt die Vorlage frei
    Render erzeugt unter dem Namen der Vorlage ein Dokument
    Das Dokument entspricht der freigegebenen Fassung

US-0017 AC-4: Freigabe scheitert, wenn render nicht erreichbar ist
    [Tags]    braucht:ausfall-render
    Eine Vorlage ist eingereicht
    Render fällt aus
    Der Reviewer versucht die Vorlage freizugeben
    [Teardown]    Render ist wieder da

US-0017 AC-5: Nach gescheiterter Freigabe bleibt die Vorlage eingereicht
    [Tags]    braucht:ausfall-render
    Eine Vorlage ist eingereicht
    Render fällt aus
    Der Reviewer versucht die Vorlage freizugeben
    Render ist wieder da
    Die Vorlage ist weiterhin eingereicht
    [Teardown]    Render ist wieder da
