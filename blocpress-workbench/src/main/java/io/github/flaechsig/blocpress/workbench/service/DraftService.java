package io.github.flaechsig.blocpress.workbench.service;

import io.github.flaechsig.blocpress.workbench.entity.Template;
import io.github.flaechsig.blocpress.workbench.entity.TemplateStatus;
import io.github.flaechsig.blocpress.workbench.entity.TestDataSet;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Legt den naechsten Entwurf eines Namens an — derselbe Weg fuer "Neuer Entwurf" und das
 * Speichern ueber WebDAV. Ob ein Entwurf entstehen darf, prueft der Aufrufer.
 */
@ApplicationScoped
public class DraftService {

    @Inject
    TemplateValidator validator;

    @Inject
    ElasticsearchIndexService elasticsearchIndexService;

    /**
     * Neuer Entwurf nach {@code previous} mit dem Inhalt {@code content}: geprueft, indiziert, mit
     * den Ignoriermustern und Testdaten (samt Soll-PDF) der Vorversion.
     */
    public Template createDraft(Template previous, byte[] content, int version) {
        Template draft = new Template();
        draft.name = previous.name;
        draft.version = version;
        draft.content = content;
        draft.status = TemplateStatus.DRAFT;
        draft.type = previous.type;
        draft.validFrom = LocalDateTime.now();
        draft.createdAt = LocalDateTime.now();
        draft.validationResult = validator.validate(content);
        draft.ignoredPatterns = copy(previous.ignoredPatterns);
        draft.persist();
        elasticsearchIndexService.indexAfterCommit(draft);

        for (TestDataSet source : TestDataSet.<TestDataSet>list("template.id", previous.id)) {
            TestDataSet testData = new TestDataSet();
            testData.template = draft;
            testData.name = source.name;
            testData.testData = source.testData;
            testData.expectedPdf = source.expectedPdf;
            testData.pdfHash = source.pdfHash;
            testData.notes = source.notes;
            testData.ignoredPatterns = copy(source.ignoredPatterns);
            testData.persist();
        }
        return draft;
    }

    private static List<String> copy(List<String> patterns) {
        return patterns != null ? new ArrayList<>(patterns) : new ArrayList<>();
    }
}
