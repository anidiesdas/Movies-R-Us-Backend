package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.MilestoneSheetImport;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Übertragungen des Meilenstein-Sheets.
 */
@ApplicationScoped
public class MilestoneSheetImportRepository implements PanacheRepository<MilestoneSheetImport> {

    /**
     * Prüfsumme der letzten Übertragung.
     *
     * @return Prüfsumme, falls es schon eine Übertragung gab
     */
    public Optional<String> lastChecksum() {
        return findAll(Sort.descending("id")).firstResultOptional().map(MilestoneSheetImport::getChecksum);
    }
}
