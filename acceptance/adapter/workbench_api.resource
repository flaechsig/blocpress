*** Settings ***
Documentation     Workbench-API über den Proxy des Studios. Die Workbench hat keine
...               API-Beschreibung; Pfade, Felder und Statuscodes stammen aus
...               blocpress-workbench TemplateResource (getestete Version 2.7.1).
Library           RequestsLibrary
Library           OperatingSystem

*** Keywords ***
Vorlage hochladen
    [Documentation]    Lädt eine ODT-Datei als Vorlage hoch und gibt ihre ID zurück.
    [Arguments]    ${name}    ${datei}
    ${inhalt}=    Get Binary File    ${datei}
    ${dateien}=    Create Dictionary    file=${{ ('vorlage.odt', $inhalt, 'application/vnd.oasis.opendocument.text') }}
    ${felder}=    Create Dictionary    name=${name}
    ${antwort}=    POST    ${STUDIO_URL}/api/workbench/templates    data=${felder}    files=${dateien}
    ...    expected_status=201
    RETURN    ${antwort.json()}[id]

Vorlage einreichen
    [Arguments]    ${id}
    POST    ${STUDIO_URL}/api/workbench/templates/${id}/submit    expected_status=200

Freigabe gelingt
    [Arguments]    ${id}
    ${body}=    Create Dictionary    newStatus=APPROVED
    PUT    ${STUDIO_URL}/api/workbench/templates/${id}/status    json=${body}
    ...    expected_status=200    timeout=90

Freigabe wird abgelehnt
    [Documentation]    Freigabe, während render nicht antwortet: die Workbench meldet 503.
    [Arguments]    ${id}
    ${body}=    Create Dictionary    newStatus=APPROVED
    PUT    ${STUDIO_URL}/api/workbench/templates/${id}/status    json=${body}
    ...    expected_status=503    timeout=90

Status der Vorlage
    [Documentation]    Gibt den Status als Fachwert zurück: eingereicht, freigegeben, Entwurf, ...
    [Arguments]    ${id}
    ${antwort}=    GET    ${STUDIO_URL}/api/workbench/templates/${id}/details    expected_status=200
    ${status}=    Set Variable    ${antwort.json()}[status]
    ${fachwert}=    Set Variable    ${{ {'DRAFT': 'Entwurf', 'SUBMITTED': 'eingereicht', 'APPROVED': 'freigegeben', 'REJECTED': 'abgelehnt', 'RETIRED': 'ausgemustert'}.get($status, $status) }}
    RETURN    ${fachwert}
