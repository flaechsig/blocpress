*** Settings ***
Documentation     Fähigkeiten der Umgebung herbeiführen und beenden (accspine ADR-0010).
Library           Process

*** Keywords ***
Fähigkeit herbeiführen
    [Arguments]    ${name}
    ${r}=    Run Process    ${FAEHIGKEITEN}[${name}][0]    shell=True
    Should Be Equal As Integers    ${r.rc}    0    msg=${r.stderr}

Fähigkeit beenden
    [Arguments]    ${name}
    Run Process    ${FAEHIGKEITEN}[${name}][1]    shell=True
