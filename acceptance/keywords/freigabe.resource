*** Settings ***
Documentation     Fachwörter zur Freigabe von Vorlagen (US-0017).
Resource          ../adapter/workbench_api.resource
Resource          ../adapter/render_api.resource
Resource          ../adapter/umgebung.resource
Resource          ../adapter/testdaten.resource

*** Keywords ***
Eine Vorlage ist eingereicht
    ${name}=    Set Variable    ACC-${{ __import__('datetime').datetime.now().strftime('%Y%m%d%H%M%S%f') }}
    ${id}=    Vorlage hochladen    ${name}    ${VORLAGE_DATEI}
    Vorlage einreichen    ${id}
    Set Test Variable    ${VORLAGE_ID}    ${id}
    Set Test Variable    ${VORLAGE_NAME}    ${name}

Der Reviewer gibt die Vorlage frei
    Freigabe gelingt    ${VORLAGE_ID}

Der Reviewer versucht die Vorlage freizugeben
    Freigabe wird abgelehnt    ${VORLAGE_ID}

Render erzeugt unter dem Namen der Vorlage ein Dokument
    ${text}=    PDF unter dem Namen erzeugen    ${VORLAGE_NAME}    ${DATEN_DATEI}
    Set Test Variable    ${DOKUMENT_TEXT}    ${text}

Das Dokument entspricht der freigegebenen Fassung
    ${erwartet}=    PDF aus der Datei erzeugen    ${VORLAGE_DATEI}    ${DATEN_DATEI}
    Should Be Equal    ${DOKUMENT_TEXT}    ${erwartet}

Die Vorlage ist weiterhin eingereicht
    ${status}=    Status der Vorlage    ${VORLAGE_ID}
    Should Be Equal    ${status}    eingereicht

Render fällt aus
    Fähigkeit herbeiführen    ausfall-render

Render ist wieder da
    Fähigkeit beenden    ausfall-render
