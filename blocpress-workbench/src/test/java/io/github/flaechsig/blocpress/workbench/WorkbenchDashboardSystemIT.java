package io.github.flaechsig.blocpress.workbench;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import io.github.flaechsig.blocpress.workbench.entity.Template;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Systemtests zu US-0048 durch die Oberflaeche: die laufende Workbench in Chromium, bedient wie
 * von Gestalter und Pruefer. Der Vorlauf fuer faellige Reviews steht bewusst nicht auf 60 Tagen.
 */
@QuarkusTest
@TestProfile(WorkbenchDashboardSystemIT.LeadOf100Days.class)
@QuarkusTestResource(value = RecordingRenderServerResource.class, restrictToAnnotatedClass = true)
class WorkbenchDashboardSystemIT {

    public static class LeadOf100Days implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("blocpress.compliance.review-lead-days", "100");
        }
    }

    private static final String BASE = "/api/workbench/templates/";
    private static final Path INVOICE = Path.of("../site/samples/quickstart/invoice.odt");

    @TestHTTPResource("/")
    URL home;

    private Playwright playwright;
    private Browser browser;
    private Page page;
    private final List<String> pageErrors = new ArrayList<>();

    @BeforeEach
    void openBrowser() {
        RecordingRenderServerResource.reset();
        PlaywrightAssertions.setDefaultAssertionTimeout(15_000);
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
        page = browser.newPage();
        page.route("https://esm.sh/**", WorkbenchDashboardSystemIT::serveLit);
        page.onPageError(pageErrors::add);
        page.onDialog(dialog -> dialog.accept());
    }

    @AfterEach
    void closeBrowser() {
        if (playwright != null) {
            playwright.close();     // beendet auch den Browser
            playwright = null;
        }
        assertEquals(List.of(), pageErrors, "Fehler in der Oberflaeche");
    }

    @Test
    @DisplayName("US-0048 AC-1: newDraftFromRegressionShowsValidAndCanBeSubmitted")
    void newDraftFromRegressionShowsValidAndCanBeSubmitted() throws Exception {
        String name = unique("ac1-ui");
        String id = upload(name, Files.readAllBytes(INVOICE));
        Response testData = RestAssured.given().contentType("application/json")
                .body("{\"name\":\"Standardfall\",\"testData\":{\"invoice\":{\"number\":\"LT-1\"}}}")
                .post(BASE + id + "/testdata");
        String testDataId = new ObjectMapper().readTree(testData.asString()).path("id").asText();
        assertEquals(200, RestAssured.given().contentType("application/octet-stream").body(pdf("Betrag 100"))
                .post(BASE + id + "/testdata/" + testDataId + "/save-expected").statusCode());
        approve(id);
        RecordingRenderServerResource.renderResponse = pdf("Betrag 200");

        open();
        click(card(name), "Öffnen");
        page.getByText("Coverage & Regression").click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("Alle ausführen"))).click();
        page.getByTitle("Neuen Draft erstellen").click();
        page.getByText("Zurück zum Dashboard").click();

        assertThat(card(name)).containsText("v2 DRAFT");
        assertThat(card(name)).containsText("✓ Valid");
        click(card(name), "→ Test");
        assertThat(card(name)).containsText("v2 SUBMITTED");
    }

    @Test
    @DisplayName("US-0048 AC-2: toTestButtonRefusesInvalidAndClearsRejection")
    void toTestButtonRefusesInvalidAndClearsRejection() throws Exception {
        String broken = unique("ac2-ui-broken");
        String brokenId = upload(broken, "kein ODT".getBytes(StandardCharsets.UTF_8));
        String name = unique("ac2-ui");
        String id = upload(name, Files.readAllBytes(INVOICE));
        assertEquals(200, RestAssured.post(BASE + id + "/submit").statusCode());
        assertEquals(200, RestAssured.given().contentType("application/json").body("{\"reason\":\"Anrede fehlt\"}")
                .post(BASE + id + "/reject").statusCode());

        open();
        assertThat(card(broken)).containsText("✗ Invalid");
        click(card(broken), "→ Test");
        assertThat(page.locator(".error")).containsText("must be valid");
        assertThat(card(broken)).containsText("v1 DRAFT");
        assertEquals("DRAFT", status(brokenId));

        click(card(name), "→ Test");
        assertThat(card(name)).containsText("v1 SUBMITTED");
        RestAssured.get(BASE + id + "/details").then()
                .body("rejectionReason", org.hamcrest.Matchers.nullValue());
    }

    @Test
    @DisplayName("US-0048 AC-2: doubleClickSubmitsOnce")
    void doubleClickSubmitsOnce() throws Exception {
        String name = unique("ac2-doppelt");
        String id = upload(name, Files.readAllBytes(INVOICE));

        open();
        card(name).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("→ Test")).dblclick();

        assertThat(card(name)).containsText("v1 SUBMITTED");
        assertEquals("SUBMITTED", status(id));
    }

    @Test
    @DisplayName("US-0048 AC-3: rejectButtonIsTheWayToReject")
    void rejectButtonIsTheWayToReject() throws Exception {
        String name = unique("ac3-ui");
        String id = upload(name, Files.readAllBytes(INVOICE));
        assertEquals(200, RestAssured.post(BASE + id + "/submit").statusCode());

        open();
        click(card(name), "✗ Ablehnen");
        page.getByPlaceholder("Was muss korrigiert werden?").pressSequentially("Anrede fehlt");
        page.locator(".modal-box").getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Ablehnen").setExact(true)).click();

        assertThat(card(name)).containsText("v1 DRAFT");
        RestAssured.get(BASE + id + "/details").then()
                .body("rejectionReason", org.hamcrest.Matchers.equalTo("Anrede fehlt"));
        // nichts fuehrt nach "Abgelehnt": der Filter ist leer und sagt das
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("Abgelehnt"))).click();
        assertThat(page.locator(".empty-state")).isVisible();
    }

    @Test
    @DisplayName("US-0048 AC-7: deleteIsOfferedAndWorksOnlyForDraftsAndRejected")
    void deleteIsOfferedAndWorksOnlyForDraftsAndRejected() throws Exception {
        String draft = unique("ac7-ui-draft");
        upload(draft, Files.readAllBytes(INVOICE));
        String submitted = unique("ac7-ui-submitted");
        assertEquals(200, RestAssured.post(BASE + upload(submitted, Files.readAllBytes(INVOICE)) + "/submit")
                .statusCode());
        String approved = unique("ac7-ui-approved");
        approve(upload(approved, Files.readAllBytes(INVOICE)));

        open();
        assertThat(button(card(submitted), "Löschen")).hasCount(0);
        assertThat(button(card(approved), "Löschen")).hasCount(0);
        click(card(draft), "Löschen");
        assertThat(card(draft)).hasCount(0);
    }

    @Test
    @DisplayName("US-0048 AC-11: dashboardMarksExactlyTheTemplatesDueForReview")
    void dashboardMarksExactlyTheTemplatesDueForReview() throws Exception {
        String expired = unique("ac11-abgelaufen");
        expiresIn(expired, -1);
        String soon = unique("ac11-bald");
        LocalDateTime until = expiresIn(soon, 80);   // innerhalb der eingestellten 100, ausserhalb von 60 Tagen
        String later = unique("ac11-spaeter");
        expiresIn(later, 120);
        String unlimited = unique("ac11-unbegrenzt");
        approve(upload(unlimited, Files.readAllBytes(INVOICE)));
        // die Kennzeichnung der produktiven Version bleibt neben einem neuen Entwurf
        String withDraft = unique("ac11-mit-entwurf");
        expiresIn(withDraft, -1);
        upload(withDraft, Files.readAllBytes(INVOICE));

        open();

        assertThat(card(expired).locator(".compliance-badge")).hasText("Abgelaufen");
        assertThat(card(withDraft).locator(".compliance-badge")).hasText("Abgelaufen");
        assertThat(card(soon).locator(".compliance-badge"))
                .hasText("Läuft ab " + until.format(DateTimeFormatter.ofPattern("d.M.yyyy")));
        assertThat(card(later)).isVisible();
        assertThat(card(later).locator(".compliance-badge")).hasCount(0);
        assertThat(card(unlimited)).isVisible();
        assertThat(card(unlimited).locator(".compliance-badge")).hasCount(0);
    }

    private void open() {
        page.navigate(home.toString());
        assertTrue(page.locator("bp-workbench").isVisible());
    }

    private Locator card(String name) {
        return page.locator(".template-card", new Page.LocatorOptions().setHasText(name));
    }

    private static Locator button(Locator card, String label) {
        return card.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(label).setExact(true));
    }

    private static void click(Locator card, String label) {
        button(card, label).click();
    }

    private LocalDateTime expiresIn(String name, int days) throws IOException {
        String id = upload(name, Files.readAllBytes(INVOICE));
        approve(id);
        LocalDateTime until = LocalDateTime.now().plusDays(days).withHour(12);
        QuarkusTransaction.requiringNew().run(() -> {
            Template t = Template.findById(UUID.fromString(id));
            t.validFrom = until.minusYears(1);
            t.validUntil = until;
        });
        return until;
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    private static String upload(String name, byte[] content) {
        Response response = RestAssured.given().multiPart("name", name)
                .multiPart("file", "template.odt", content, "application/vnd.oasis.opendocument.text")
                .post("/api/workbench/templates");
        assertEquals(201, response.statusCode(), response.asString());
        return response.jsonPath().getString("id");
    }

    private static void approve(String id) {
        assertEquals(200, RestAssured.post(BASE + id + "/submit").statusCode());
        assertEquals(200, RestAssured.given().contentType("application/json").body("{\"newStatus\":\"APPROVED\"}")
                .put(BASE + id + "/status").statusCode());
    }

    private static String status(String id) {
        return RestAssured.get(BASE + id + "/details").jsonPath().getString("status");
    }

    // --- Lit ohne Netz: die Fassung von esm.sh aus dem Maven-Repository (org.mvnpm) ---

    private static final Map<String, String> VERSIONS = Map.of(
            "lit", "3.2.1", "lit-html", "3.2.1", "lit-element", "4.1.1", "reactive-element", "2.0.4");
    private static final Pattern BARE_IMPORT =
            Pattern.compile("(from|import)\"((?:@lit/reactive-element|lit-html|lit-element)(?:/[^\"]*)?)\"");

    private static void serveLit(Route route) {
        String path = route.request().url().replaceFirst("^https://esm\\.sh/", "");
        String file = path.equals("lit@3.2.1") ? "lit/index.js" : path.replaceFirst("^npm/", "");
        int slash = file.indexOf('/');
        String library = file.substring(0, slash);
        String resource = "META-INF/resources/_static/" + library + "/" + VERSIONS.get(library) + file.substring(slash);
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                route.fulfill(new Route.FulfillOptions().setStatus(404));
                return;
            }
            Matcher imports = BARE_IMPORT.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            String script = imports.replaceAll(m -> {
                String module = m.group(2).replace("@lit/", "");
                if (!module.contains("/")) {
                    module = module + "/" + module + ".js";
                }
                return Matcher.quoteReplacement(m.group(1) + "\"https://esm.sh/npm/" + module + "\"");
            });
            route.fulfill(new Route.FulfillOptions()
                    .setContentType("text/javascript")
                    .setHeaders(Map.of("Access-Control-Allow-Origin", "*", "Content-Type", "text/javascript"))
                    .setBody(script));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static byte[] pdf(String line) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(PDType1Font.HELVETICA, 12);
                content.newLineAtOffset(72, 700);
                content.showText(line);
                content.endText();
            }
            document.save(out);
            return out.toByteArray();
        }
    }
}
