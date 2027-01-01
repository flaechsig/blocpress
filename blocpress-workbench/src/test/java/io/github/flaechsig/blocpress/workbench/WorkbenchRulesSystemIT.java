package io.github.flaechsig.blocpress.workbench;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.flaechsig.blocpress.workbench.entity.Template;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Systemtests zu US-0048: die laufende Workbench ueber HTTP und WebDAV, so wie Oberflaeche,
 * LibreOffice und andere Clients sie erreichen. render ist ein mitschreibender Mock.
 */
@QuarkusTest
@QuarkusTestResource(value = RecordingRenderServerResource.class, restrictToAnnotatedClass = true)
class WorkbenchRulesSystemIT {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String BASE = "/api/workbench/templates/";
    private static final Path INVOICE = Path.of("../site/samples/quickstart/invoice.odt");
    private static final Path OTHER = Path.of("../blocpress-core/src/test/resources/header_footer.odt");
    private static final byte[] BROKEN = "kein ODT".getBytes(StandardCharsets.UTF_8);

    @BeforeEach
    void reset() {
        RecordingRenderServerResource.reset();
    }

    @Test
    @DisplayName("US-0048 AC-1: newDraftIsValidatedAtOnce")
    void newDraftIsValidatedAtOnce() throws Exception {
        String valid = approved(unique("ac1"));
        Response created = RestAssured.post(BASE + valid + "/new-draft");
        assertEquals(201, created.statusCode(), created.asString());
        JsonNode draft = json(created);
        assertTrue(draft.path("isValid").asBoolean(), created.asString());
        assertEquals(200, RestAssured.post(BASE + draft.path("id").asText() + "/submit").statusCode());

        // ein inzwischen ungueltiger Stand ergibt einen Entwurf "Invalid", der sich nicht einreichen laesst
        String name = unique("ac1-kaputt");
        String source = approved(name);
        QuarkusTransaction.requiringNew().run(() -> {
            Template t = Template.findById(UUID.fromString(source));
            t.content = BROKEN;
        });
        JsonNode invalid = json(RestAssured.post(BASE + source + "/new-draft"));
        assertFalse(invalid.path("isValid").asBoolean(), invalid.toString());
        assertFalse(details(invalid.path("id").asText()).path("validationResult").isNull(), "nicht geprueft");
        assertEquals(400, RestAssured.post(BASE + invalid.path("id").asText() + "/submit").statusCode());
    }

    @Test
    @DisplayName("US-0048 AC-2: everyWayOfSubmittingChecksValidityAndClearsRejection")
    void everyWayOfSubmittingChecksValidityAndClearsRejection() throws Exception {
        String invalid = upload(unique("ac2-invalid"), BROKEN);
        assertEquals(400, RestAssured.post(BASE + invalid + "/submit").statusCode());
        Response viaStatus = status(invalid, "SUBMITTED");
        assertEquals(400, viaStatus.statusCode(), viaStatus.asString());
        assertTrue(viaStatus.asString().contains("valid"), viaStatus.asString());
        assertEquals("DRAFT", details(invalid).path("status").asText());

        String id = upload(unique("ac2"), Files.readAllBytes(INVOICE));
        assertEquals(200, status(id, "SUBMITTED").statusCode());
        assertEquals(200, reject(id).statusCode());
        assertEquals("Anrede fehlt", details(id).path("rejectionReason").asText());
        assertEquals(200, status(id, "SUBMITTED").statusCode());
        assertTrue(details(id).path("rejectionReason").isNull(), details(id).toString());
        assertTrue(details(id).path("rejectedAt").isNull(), details(id).toString());
    }

    @Test
    @DisplayName("US-0048 AC-3: statusChangeCannotReject")
    void statusChangeCannotReject() throws Exception {
        String id = submitted(unique("ac3"));

        assertEquals(400, status(id, "REJECTED").statusCode());
        assertEquals("SUBMITTED", details(id).path("status").asText());
        assertEquals(200, reject(id).statusCode());
        assertEquals("DRAFT", details(id).path("status").asText());
    }

    @Test
    @DisplayName("US-0048 AC-4: designPathOpensTheVersionInProgressElseTheValidApprovedOne")
    void designPathOpensTheVersionInProgressElseTheValidApprovedOne() throws Exception {
        for (String prefix : new String[]{"/api/webdav/design/", "/api/webdav/"}) {
            String name = unique("ac4-open");
            byte[] v1 = Files.readAllBytes(INVOICE);
            byte[] v2 = Files.readAllBytes(OTHER);
            String path = prefix + "templates/" + name + ".odt";
            approved(name);
            assertArrayEquals(v1, RestAssured.get(path).asByteArray(), "gueltiger freigegebener Stand");
            assertEquals(207, RestAssured.request("PROPFIND", path).statusCode());
            assertTrue(listing(prefix + "templates/").contains(name + ".odt"));

            assertEquals(201, put(path, v2).statusCode());
            assertArrayEquals(v2, RestAssured.get(path).asByteArray(), "Version in Arbeit");
        }
    }

    @Test
    @DisplayName("US-0048 AC-4: savingChangesADraftOrCreatesTheNextOneWithTestData")
    void savingChangesADraftOrCreatesTheNextOneWithTestData() throws Exception {
        String name = unique("ac4-save");
        String path = "/api/webdav/design/templates/" + name + ".odt";
        String v1 = upload(name, Files.readAllBytes(INVOICE));
        String testData = testData(v1);
        assertEquals(200, RestAssured.given().contentType("application/octet-stream").body("soll".getBytes())
                .post(BASE + v1 + "/testdata/" + testData + "/save-expected").statusCode());
        assertEquals(204, put(path, Files.readAllBytes(OTHER)).statusCode(), "Entwurf wird geaendert");
        assertEquals(1, latest(name).path("version").asInt());
        approve(v1);

        assertEquals(201, put(path, Files.readAllBytes(INVOICE)).statusCode(), "neuer Entwurf");
        JsonNode draft = latest(name);
        assertEquals(2, draft.path("version").asInt());
        assertEquals("DRAFT", draft.path("status").asText());
        assertTrue(draft.path("isValid").asBoolean());
        JsonNode copied = json(RestAssured.get(BASE + draft.path("id").asText() + "/testdata"));
        assertEquals(1, copied.size(), copied.toString());
        assertEquals("Standardfall", copied.get(0).path("name").asText());
        assertTrue(copied.get(0).path("hasExpectedPdf").asBoolean(), copied.toString());
        assertEquals("APPROVED", details(v1).path("status").asText(), "die freigegebene Version bleibt");

        // auch aus einem zurueckgezogenen Stand entsteht ein neuer Entwurf
        String retired = unique("ac4-retired");
        String id = approved(retired);
        assertEquals(200, status(id, "RETIRED").statusCode());
        String retiredPath = "/api/webdav/design/templates/" + retired + ".odt";
        assertEquals(404, RestAssured.get(retiredPath).statusCode());
        assertEquals(201, put(retiredPath, Files.readAllBytes(INVOICE)).statusCode());
        assertEquals(2, latest(retired).path("version").asInt());
    }

    @Test
    @DisplayName("US-0048 AC-4: savingIsRefusedWhileSubmittedOrRejected")
    void savingIsRefusedWhileSubmittedOrRejected() throws Exception {
        String name = unique("ac4-review");
        String path = "/api/webdav/design/templates/" + name + ".odt";
        String id = submitted(name);
        byte[] original = RestAssured.get(path).asByteArray();

        assertEquals(403, put(path, Files.readAllBytes(OTHER)).statusCode(), "eingereicht");
        // "abgelehnt" gibt es nur noch aus Altbestand
        QuarkusTransaction.requiringNew().run(() -> {
            Template t = Template.findById(UUID.fromString(id));
            t.status = io.github.flaechsig.blocpress.workbench.entity.TemplateStatus.REJECTED;
        });
        assertEquals(403, put(path, Files.readAllBytes(OTHER)).statusCode(), "abgelehnt");
        assertArrayEquals(original, RestAssured.get(path).asByteArray());
        assertEquals(1, latest(name).path("version").asInt());
    }

    @Test
    @DisplayName("US-0048 AC-5: releasedListShowsEachNameOnceAndOnlyWhileValid")
    void releasedListShowsEachNameOnceAndOnlyWhileValid() throws Exception {
        String twice = unique("ac5-zweimal");
        approved(twice);
        approve(upload(twice, Files.readAllBytes(INVOICE)));
        String expired = unique("ac5-abgelaufen");
        setValidity(approved(expired), LocalDateTime.now().minusYears(2), LocalDateTime.now().minusDays(1));
        String future = unique("ac5-kuenftig");
        setValidity(approved(future), LocalDateTime.now().plusDays(5), null);

        String list = listing("/api/webdav/released/templates/");

        assertEquals(1, list.split("<D:displayname>" + twice + ".odt<", -1).length - 1, list);
        assertFalse(list.contains(expired), list);
        assertFalse(list.contains(future), list);
        assertFalse(listing("/api/webdav/released/bausteine/").contains(twice), "Vorlage unter Bausteinen");
    }

    @Test
    @DisplayName("US-0048 AC-6: optionsOnASingleFile")
    void optionsOnASingleFile() {
        for (String path : new String[]{"/api/webdav/templates/x.odt", "/api/webdav/design/templates/x.odt",
                "/api/webdav/design/bausteine/x.odt", "/api/webdav/released/templates/x.odt"}) {
            Response options = RestAssured.options(path);
            assertEquals(200, options.statusCode(), path);
            assertEquals("1", options.header("DAV"), path);
            assertTrue(options.header("Allow").contains("PROPFIND"), path + " " + options.header("Allow"));
            assertEquals(!path.contains("released"), options.header("Allow").contains("PUT"), path);
        }
    }

    @Test
    @DisplayName("US-0048 AC-7: onlyDraftsAndRejectedTemplatesCanBeDeleted")
    void onlyDraftsAndRejectedTemplatesCanBeDeleted() throws Exception {
        String submitted = submitted(unique("ac7-submitted"));
        assertEquals(409, RestAssured.delete(BASE + submitted).statusCode());
        approve(submitted, false);
        assertEquals(409, RestAssured.delete(BASE + submitted).statusCode());
        assertEquals(200, status(submitted, "RETIRED").statusCode());
        assertEquals(409, RestAssured.delete(BASE + submitted).statusCode());
        assertEquals("RETIRED", details(submitted).path("status").asText());

        String draft = upload(unique("ac7-draft"), Files.readAllBytes(INVOICE));
        assertEquals(204, RestAssured.delete(BASE + draft).statusCode());
        String rejected = submitted(unique("ac7-rejected"));
        QuarkusTransaction.requiringNew().run(() -> {
            Template t = Template.findById(UUID.fromString(rejected));
            t.status = io.github.flaechsig.blocpress.workbench.entity.TemplateStatus.REJECTED;
        });
        assertEquals(204, RestAssured.delete(BASE + rejected).statusCode());
    }

    @Test
    @DisplayName("US-0048 AC-8: testDataIsOnlyReachableThroughItsOwnTemplate")
    void testDataIsOnlyReachableThroughItsOwnTemplate() throws Exception {
        String own = upload(unique("ac8-own"), Files.readAllBytes(INVOICE));
        String foreign = upload(unique("ac8-foreign"), Files.readAllBytes(INVOICE));
        String testData = testData(own);
        assertEquals(200, RestAssured.given().contentType("application/octet-stream").body("soll".getBytes())
                .post(BASE + own + "/testdata/" + testData + "/save-expected").statusCode());
        String wrong = BASE + foreign + "/testdata/" + testData;

        assertEquals(404, RestAssured.get(wrong).statusCode());
        assertEquals(404, RestAssured.given().contentType("application/json")
                .body("{\"name\":\"fremd\",\"testData\":{}}").put(wrong).statusCode());
        assertEquals(404, RestAssured.delete(wrong).statusCode());
        assertEquals(404, RestAssured.given().contentType("application/octet-stream").body("fremd".getBytes())
                .post(wrong + "/save-expected").statusCode());
        assertEquals(404, RestAssured.get(wrong + "/expected-pdf").statusCode());
        String unknown = BASE + own + "/testdata/" + UUID.randomUUID();
        assertEquals(404, RestAssured.delete(unknown).statusCode());
        assertEquals(404, RestAssured.given().contentType("application/octet-stream").body("x".getBytes())
                .post(unknown + "/save-expected").statusCode());

        Response unchanged = RestAssured.get(BASE + own + "/testdata/" + testData);
        assertEquals("Standardfall", json(unchanged).path("name").asText());
        assertEquals("soll", RestAssured.get(BASE + own + "/testdata/" + testData + "/expected-pdf").asString());
    }

    @Test
    @DisplayName("US-0048 AC-9: onlyApprovedAndRetiredTemplatesCanBeCopied")
    void onlyApprovedAndRetiredTemplatesCanBeCopied() throws Exception {
        String id = upload(unique("ac9"), Files.readAllBytes(INVOICE));
        assertEquals(409, duplicate(id, unique("ac9-kopie")).statusCode(), "Entwurf");
        assertEquals(200, RestAssured.post(BASE + id + "/submit").statusCode());
        assertEquals(409, duplicate(id, unique("ac9-kopie")).statusCode(), "eingereicht");
        approve(id, false);
        assertEquals(201, duplicate(id, unique("ac9-kopie")).statusCode(), "freigegeben");
        assertEquals(200, status(id, "RETIRED").statusCode());
        assertEquals(201, duplicate(id, unique("ac9-kopie")).statusCode(), "zurueckgezogen");
    }

    @Test
    @DisplayName("US-0048 AC-10: missingFileOrNameIsAnsweredWithAMessage")
    void missingFileOrNameIsAnsweredWithAMessage() throws Exception {
        String name = unique("ac10");
        assertBadRequest(RestAssured.given().multiPart("name", name).post("/api/workbench/templates"), "File");
        assertFalse(RestAssured.get("/api/workbench/templates").asString().contains(name));

        String draft = upload(unique("ac10-draft"), Files.readAllBytes(INVOICE));
        assertBadRequest(RestAssured.given().multiPart("other", "x").put(BASE + draft + "/content"), "File");
        assertArrayEquals(Files.readAllBytes(INVOICE), RestAssured.get(BASE + draft).asByteArray());

        String source = approved(unique("ac10-source"));
        for (String body : new String[]{"{}", "{\"name\":null}", "{\"name\":\"  \"}", ""}) {
            assertBadRequest(RestAssured.given().contentType("application/json").body(body)
                    .post(BASE + source + "/duplicate"), "Name");
        }
    }

    private static void assertBadRequest(Response response, String about) throws Exception {
        assertEquals(400, response.statusCode(), response.asString());
        assertTrue(json(response).path("error").asText().contains(about), response.asString());
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    private static JsonNode json(Response response) throws Exception {
        return MAPPER.readTree(response.asString());
    }

    private static String upload(String name, byte[] content) throws Exception {
        Response response = RestAssured.given().multiPart("name", name)
                .multiPart("file", "template.odt", content, "application/vnd.oasis.opendocument.text")
                .post("/api/workbench/templates");
        assertEquals(201, response.statusCode(), response.asString());
        return json(response).path("id").asText();
    }

    private static String submitted(String name) throws Exception {
        String id = upload(name, Files.readAllBytes(INVOICE));
        assertEquals(200, RestAssured.post(BASE + id + "/submit").statusCode());
        return id;
    }

    private static String approved(String name) throws Exception {
        String id = submitted(name);
        approve(id, false);
        return id;
    }

    private static void approve(String id) {
        approve(id, true);
    }

    private static void approve(String id, boolean submit) {
        if (submit) {
            assertEquals(200, RestAssured.post(BASE + id + "/submit").statusCode());
        }
        Response response = status(id, "APPROVED");
        assertEquals(200, response.statusCode(), response.asString());
    }

    private static Response status(String id, String newStatus) {
        return RestAssured.given().contentType("application/json").body("{\"newStatus\":\"" + newStatus + "\"}")
                .put(BASE + id + "/status");
    }

    private static Response reject(String id) {
        return RestAssured.given().contentType("application/json").body("{\"reason\":\"Anrede fehlt\"}")
                .post(BASE + id + "/reject");
    }

    private static Response duplicate(String id, String name) {
        return RestAssured.given().contentType("application/json").body("{\"name\":\"" + name + "\"}")
                .post(BASE + id + "/duplicate");
    }

    private static Response put(String path, byte[] content) {
        return RestAssured.given().body(content).put(path);
    }

    private static String listing(String path) {
        Response response = RestAssured.request("PROPFIND", path);
        assertEquals(207, response.statusCode(), response.asString());
        return response.asString();
    }

    private static JsonNode details(String id) throws Exception {
        return json(RestAssured.get(BASE + id + "/details"));
    }

    /** Neuester Eintrag eines Namens aus der Liste: die Version in Arbeit, sonst die freigegebene. */
    private static JsonNode latest(String name) throws Exception {
        for (JsonNode entry : json(RestAssured.get("/api/workbench/templates"))) {
            if (name.equals(entry.path("name").asText())) {
                return entry;
            }
        }
        throw new AssertionError("nicht in der Liste: " + name);
    }

    private static String testData(String templateId) throws Exception {
        Response response = RestAssured.given().contentType("application/json")
                .body("{\"name\":\"Standardfall\",\"testData\":{\"invoice\":{\"number\":\"LT-1\"}}}")
                .post(BASE + templateId + "/testdata");
        assertEquals(201, response.statusCode(), response.asString());
        return json(response).path("id").asText();
    }

    private static void setValidity(String id, LocalDateTime from, LocalDateTime until) {
        QuarkusTransaction.requiringNew().run(() -> {
            Template t = Template.findById(UUID.fromString(id));
            t.validFrom = from;
            t.validUntil = until;
        });
    }
}
