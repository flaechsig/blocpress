*** Settings ***
Documentation     render-API nach blocpress-render/src/main/resources/META-INF/openapi.yml
...               (POST /api/render/{name}, POST /api/render/template).
Library           RequestsLibrary
Library           OperatingSystem
Library           Process

*** Keywords ***
PDF unter dem Namen erzeugen
    [Documentation]    POST /api/render/{name} mit RenderByNameRequest; gibt den Text des PDF zurück.
    [Arguments]    ${name}    ${daten_datei}
    ${daten}=    Evaluate    json.loads(open($daten_datei, encoding='utf-8').read())    modules=json
    ${body}=    Create Dictionary    data=${daten}    outputType=pdf
    ${antwort}=    POST    ${RENDER_URL}/api/render/${name}    json=${body}    expected_status=200    timeout=60
    Should Start With    ${antwort.content}    %PDF    msg=Antwort ist kein PDF
    ${text}=    Text des PDF    ${antwort.content}
    RETURN    ${text}

PDF aus der Datei erzeugen
    [Documentation]    POST /api/render/template (multipart, Accept application/pdf); gibt den Text zurück.
    [Arguments]    ${vorlage_datei}    ${daten_datei}
    ${inhalt}=    Get Binary File    ${vorlage_datei}
    ${daten}=    Get File    ${daten_datei}
    ${dateien}=    Create Dictionary
    ...    template=${{ ('vorlage.odt', $inhalt, 'application/vnd.oasis.opendocument.text') }}
    ...    data=${{ ('daten.json', $daten, 'application/json') }}
    ${kopf}=    Create Dictionary    Accept=application/pdf
    ${antwort}=    POST    ${RENDER_URL}/api/render/template    files=${dateien}    headers=${kopf}
    ...    expected_status=200    timeout=60
    ${text}=    Text des PDF    ${antwort.content}
    RETURN    ${text}

Text des PDF
    [Arguments]    ${pdf}
    ${datei}=    Set Variable    ${TEMPDIR}/acc-${{ __import__('uuid').uuid4().hex }}.pdf
    Create Binary File    ${datei}    ${pdf}
    ${r}=    Run Process    pdftotext    -layout    ${datei}    -
    Remove File    ${datei}
    Should Be Equal As Integers    ${r.rc}    0    msg=${r.stderr}
    RETURN    ${r.stdout}
