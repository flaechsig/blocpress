package io.github.flaechsig.blocpress.workbench;

import io.github.flaechsig.blocpress.workbench.entity.Template;
import io.github.flaechsig.blocpress.workbench.entity.TemplateStatus;
import io.github.flaechsig.blocpress.workbench.entity.TemplateType;
import io.github.flaechsig.blocpress.workbench.service.ElasticsearchIndexService;
import io.github.flaechsig.blocpress.workbench.service.TemplateValidator;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.OPTIONS;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * WebDAV endpoint for accessing templates and Bausteine via HTTP.
 *
 * URL-Schema (REQ-0044, ADR-0018):
 *   GET/PUT  /api/webdav/design/{bausteine|templates}/{name}.odt   → Entwurf (read-write)
 *   GET      /api/webdav/released/{bausteine|templates}/{name}.odt → gueltiger freigegebener Stand (read-only)
 *   PROPFIND /api/webdav/{design|released}/{collection}/           → directory listing (207)
 *   OPTIONS  /api/webdav/                                         → DAV: 1
 * Der bisherige Entwurfspfad /api/webdav/{bausteine|templates}/… bleibt bis Release 3.0 als Alias.
 */
@Path("/api/webdav")
public class WebDavResource {

    @Inject
    TemplateValidator validator;

    @Inject
    ElasticsearchIndexService elasticsearchIndexService;

    @Inject
    io.github.flaechsig.blocpress.workbench.service.DraftService draftService;

    private static final String ODT_CONTENT_TYPE = "application/vnd.oasis.opendocument.text";

    // ===== OPTIONS — DAV capability advertisement =====

    @OPTIONS
    public Response options() {
        return Response.ok()
                .header("DAV", "1")
                .header("Allow", "GET, PUT, OPTIONS, PROPFIND")
                .build();
    }

    // ===== GET — DRAFT (read-write) collections =====

    private static final String DESIGN = "/api/webdav/design/";
    /** Bisheriger Entwurfspfad, Alias bis Release 3.0. */
    private static final String LEGACY = "/api/webdav/";

    @GET
    @Path("design/{collection}/{name}.odt")
    @Produces(ODT_CONTENT_TYPE)
    public Response getDesign(@PathParam("collection") String collection,
                              @PathParam("name") String name) {
        return getDraft(collection, name);
    }

    @GET
    @Path("{collection}/{name}.odt")
    @Produces(ODT_CONTENT_TYPE)
    public Response getDraft(@PathParam("collection") String collection,
                             @PathParam("name") String name) {
        TemplateType type = resolveType(collection);
        Template template = findDesign(name, type);
        if (template == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return odtResponse(template);
    }

    // ===== GET — APPROVED (released, read-only) collections =====

    @GET
    @Path("released/{collection}/{name}.odt")
    @Produces(ODT_CONTENT_TYPE)
    public Response getReleased(@PathParam("collection") String collection,
                                @PathParam("name") String name) {
        TemplateType type = resolveType(collection);
        Template template = Template.findLatestActiveByName(name);
        if (template == null || template.type != type) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return odtResponse(template);
    }

    // ===== PUT — update DRAFT content =====

    @PUT
    @Path("design/{collection}/{name}.odt")
    @Transactional
    public Response putDesign(@PathParam("collection") String collection,
                              @PathParam("name") String name,
                              byte[] content) {
        return putDraft(DESIGN, collection, name, content);
    }

    @PUT
    @Path("{collection}/{name}.odt")
    @Transactional
    public Response putDraft(@PathParam("collection") String collection,
                             @PathParam("name") String name,
                             byte[] content) {
        return putDraft(LEGACY, collection, name, content);
    }

    private Response putDraft(String prefix, String collection, String name, byte[] content) {
        TemplateType type = resolveType(collection);
        Template template = findInProgress(name, type);
        if (template == null) {
            // Keine Version in Arbeit: Speichern legt den naechsten Entwurf an (ADR-0011);
            // Name nicht vom anderen Typ (REQ-0039)
            TemplateResource.requireFreeForNewDraft(name, type);
            Template previous = findLatestVersion(name, type);
            if (previous == null) {
                template = new Template();
                template.name = name;
                template.type = type;
                template.status = TemplateStatus.DRAFT;
                template.version = 1;
                template.validFrom = java.time.LocalDateTime.now();
                template.createdAt = java.time.LocalDateTime.now();
                template.content = content;
                // wie beim Upload: validieren (Felder/Schema, Einreichbarkeit) und indizieren
                template.validationResult = validator.validate(content);
                template.persist();
                elasticsearchIndexService.indexAfterCommit(template);
            } else {
                draftService.createDraft(previous, content, previous.version + 1);
            }
            return Response.created(
                jakarta.ws.rs.core.UriBuilder.fromPath(prefix + "{c}/{n}.odt")
                    .build(collection, name)
            ).build();
        }
        if (template.status != TemplateStatus.DRAFT) {
            throw new WebApplicationException(
                "Only DRAFT documents can be updated via WebDAV",
                Response.Status.FORBIDDEN
            );
        }
        template.content = content;
        // in LibreOffice bearbeitet: Feldliste/Schema neu ermitteln, sonst bleiben sie veraltet
        template.validationResult = validator.validate(content);
        template.persist();
        elasticsearchIndexService.indexAfterCommit(template);
        return Response.noContent().build();
    }

    // ===== PUT — released is read-only =====

    @PUT
    @Path("released/{collection}/{name}.odt")
    public Response putReleased() {
        throw new WebApplicationException(
            "Released documents are read-only",
            Response.Status.FORBIDDEN
        );
    }

    // ===== PROPFIND — directory listing (JAX-RS custom method via @HttpMethod) =====

    @OPTIONS
    @Path("design/{collection}/")
    public Response optionsDesignCollection() {
        return optionsCollection();
    }

    @OPTIONS
    @Path("{collection}/")
    public Response optionsCollection() {
        return Response.ok()
                .header("DAV", "1")
                .header("Allow", "GET, PUT, OPTIONS, PROPFIND")
                .build();
    }

    @OPTIONS
    @Path("released/{collection}/")
    public Response optionsReleasedCollection() {
        return Response.ok()
                .header("DAV", "1")
                .header("Allow", "GET, OPTIONS, PROPFIND")
                .build();
    }

    // LibreOffice & Co. fragen auch die einzelne Datei nach ihren Faehigkeiten
    @OPTIONS
    @Path("design/{collection}/{name}.odt")
    public Response optionsDesignFile() {
        return optionsCollection();
    }

    @OPTIONS
    @Path("{collection}/{name}.odt")
    public Response optionsFile() {
        return optionsCollection();
    }

    @OPTIONS
    @Path("released/{collection}/{name}.odt")
    public Response optionsReleasedFile() {
        return optionsReleasedCollection();
    }

    @PROPFIND
    @Path("design/{collection}/")
    @Produces("application/xml")
    public Response propfindDesign(@PathParam("collection") String collection) {
        return buildPropfind(DESIGN, collection, false);
    }

    @PROPFIND
    @Path("{collection}/")
    @Produces("application/xml")
    public Response propfind(@PathParam("collection") String collection) {
        return buildPropfind(LEGACY, collection, false);
    }

    @PROPFIND
    @Path("design/{collection}/{name}.odt")
    @Produces("application/xml")
    public Response propfindDesignFile(@PathParam("collection") String collection,
                                       @PathParam("name") String name) {
        return propfindDraftFile(DESIGN, collection, name);
    }

    @PROPFIND
    @Path("{collection}/{name}.odt")
    @Produces("application/xml")
    public Response propfindFile(@PathParam("collection") String collection,
                                 @PathParam("name") String name) {
        return propfindDraftFile(LEGACY, collection, name);
    }

    private Response propfindDraftFile(String prefix, String collection, String name) {
        TemplateType type = resolveType(collection);
        Template template = findDesign(name, type);
        if (template == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return buildFilePropfind(prefix + collection + "/" + name + ".odt", name, template);
    }

    @PROPFIND
    @Path("released/{collection}/")
    @Produces("application/xml")
    public Response propfindReleased(@PathParam("collection") String collection) {
        return buildPropfind("/api/webdav/released/", collection, true);
    }

    @PROPFIND
    @Path("released/{collection}/{name}.odt")
    @Produces("application/xml")
    public Response propfindReleasedFile(@PathParam("collection") String collection,
                                         @PathParam("name") String name) {
        TemplateType type = resolveType(collection);
        Template template = Template.findLatestActiveByName(name);
        if (template == null || template.type != type) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return buildFilePropfind("/api/webdav/released/" + collection + "/" + name + ".odt", name, template);
    }

    // ===== Helpers =====

    private TemplateType resolveType(String collection) {
        if ("bausteine".equalsIgnoreCase(collection)) return TemplateType.BAUSTEIN;
        if ("templates".equalsIgnoreCase(collection)) return TemplateType.TEMPLATE;
        throw new WebApplicationException(
            "Unknown collection '" + collection + "'. Use 'bausteine' or 'templates'.",
            Response.Status.NOT_FOUND
        );
    }

    /** Was der Entwurfspfad zeigt: die Version in Arbeit, sonst die gueltige freigegebene. */
    private Template findDesign(String name, TemplateType type) {
        Template inProgress = findInProgress(name, type);
        return inProgress != null ? inProgress : findReleased(name, type);
    }

    private Template findInProgress(String name, TemplateType type) {
        return Template.<Template>find(
            "name = ?1 AND type = ?2 AND status IN (?3, ?4, ?5) ORDER BY version DESC", name, type,
            TemplateStatus.DRAFT, TemplateStatus.SUBMITTED, TemplateStatus.REJECTED
        ).firstResult();
    }

    private Template findReleased(String name, TemplateType type) {
        Template template = Template.findLatestActiveByName(name);
        return template != null && template.type == type ? template : null;
    }

    private Template findLatestVersion(String name, TemplateType type) {
        return Template.<Template>find(
            "name = ?1 AND type = ?2 ORDER BY version DESC", name, type
        ).firstResult();
    }

    private Response odtResponse(Template template) {
        return Response.ok(template.content)
                .type(ODT_CONTENT_TYPE)
                .header("Content-Disposition", "attachment; filename=\"" + template.name + ".odt\"")
                .header("X-Template-Name", template.name)
                .header("X-Template-Status", template.status.toString())
                .header("X-Template-Version", template.version.toString())
                .build();
    }

    private Response buildFilePropfind(String href, String name, Template template) {
        long size = template.content != null ? template.content.length : 0;
        String xml = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
            "<D:multistatus xmlns:D=\"DAV:\">\n" +
            "  <D:response>\n" +
            "    <D:href>" + href + "</D:href>\n" +
            "    <D:propstat>\n" +
            "      <D:prop>\n" +
            "        <D:displayname>" + name + ".odt</D:displayname>\n" +
            "        <D:getcontenttype>" + ODT_CONTENT_TYPE + "</D:getcontenttype>\n" +
            "        <D:getcontentlength>" + size + "</D:getcontentlength>\n" +
            "        <D:resourcetype/>\n" +
            "      </D:prop>\n" +
            "      <D:status>HTTP/1.1 200 OK</D:status>\n" +
            "    </D:propstat>\n" +
            "  </D:response>\n" +
            "</D:multistatus>";
        return Response.status(207)
                .type("application/xml; charset=utf-8")
                .entity(xml)
                .build();
    }

    private Response buildPropfind(String prefix, String collection, boolean releasedOnly) {
        TemplateType type = resolveType(collection);
        String basePath = prefix + collection + "/";

        // je Name ein Eintrag, und nur, was sich unter diesem Pfad auch oeffnen laesst
        List<Template> templates = Template.<Template>find("type = ?1 ORDER BY name ASC", type).list().stream()
                .map(t -> t.name)
                .distinct()
                .map(name -> releasedOnly ? findReleased(name, type) : findDesign(name, type))
                .filter(java.util.Objects::nonNull)
                .toList();

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        xml.append("<D:multistatus xmlns:D=\"DAV:\">\n");
        // Entry for the collection itself — required by WebDAV clients (RFC 4918)
        xml.append("  <D:response>\n");
        xml.append("    <D:href>").append(basePath).append("</D:href>\n");
        xml.append("    <D:propstat>\n");
        xml.append("      <D:prop>\n");
        xml.append("        <D:displayname>").append(collection).append("</D:displayname>\n");
        xml.append("        <D:resourcetype><D:collection/></D:resourcetype>\n");
        xml.append("      </D:prop>\n");
        xml.append("      <D:status>HTTP/1.1 200 OK</D:status>\n");
        xml.append("    </D:propstat>\n");
        xml.append("  </D:response>\n");
        for (Template t : templates) {
            long size = t.content != null ? t.content.length : 0;
            xml.append("  <D:response>\n");
            xml.append("    <D:href>").append(basePath).append(t.name).append(".odt</D:href>\n");
            xml.append("    <D:propstat>\n");
            xml.append("      <D:prop>\n");
            xml.append("        <D:displayname>").append(t.name).append(".odt</D:displayname>\n");
            xml.append("        <D:getcontenttype>").append(ODT_CONTENT_TYPE).append("</D:getcontenttype>\n");
            xml.append("        <D:getcontentlength>").append(size).append("</D:getcontentlength>\n");
            xml.append("        <D:resourcetype/>\n");
            xml.append("      </D:prop>\n");
            xml.append("      <D:status>HTTP/1.1 200 OK</D:status>\n");
            xml.append("    </D:propstat>\n");
            xml.append("  </D:response>\n");
        }
        xml.append("</D:multistatus>");

        return Response.status(207)
                .type("application/xml; charset=utf-8")
                .entity(xml.toString())
                .build();
    }
}
