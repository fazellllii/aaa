package ma.provinceberkane.cp_myProject.BetVisite.service;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisite;
import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisiteSortie;
import ma.provinceberkane.cp_myProject.BetVisite.repository.BetVisiteRepository;
import ma.provinceberkane.cp_myProject.BetVisite.repository.BetVisiteSortieRepository;
import ma.provinceberkane.cp_myProject._exception.ItemNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BetVisiteServiceImpl implements BetVisiteService {

    private final BetVisiteRepository betVisiteRepository;
    private final BetVisiteSortieRepository betVisiteSortieRepository;

    @Override
    public List<BetVisite> getVisitesByBetUserId(String betUserId) {
        if (betUserId == null || betUserId.isBlank()) {
            return Collections.emptyList();
        }
        return betVisiteRepository.findByBetUserId(betUserId);
    }

    @Override
    public BetVisite confirmVisite(String visiteId) {
        if (visiteId == null || visiteId.isBlank()) {
            throw new IllegalArgumentException("visiteId is required");
        }
        Optional<BetVisite> existing = betVisiteRepository.findById(visiteId);
        if (existing.isEmpty()) {
            throw new ItemNotFoundException("BetVisite with ID " + visiteId + " not found");
        }
        BetVisite visite = existing.get();
        if ("CONFIRMED".equalsIgnoreCase(visite.getStatus())) {
            throw new IllegalStateException("BetVisite already confirmed");
        }
        visite.setStatus("CONFIRMED");
        visite.setConfirmedAt(java.time.Instant.now());
        return betVisiteRepository.save(visite);
    }

    @Override
    public List<BetVisiteSortie> getSortiesByBetUserId(String betUserId) {
        if (betUserId == null || betUserId.isBlank()) {
            return Collections.emptyList();
        }
        List<BetVisite> visites = betVisiteRepository.findByBetUserId(betUserId);
        if (visites.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> lotIds = visites.stream()
                .map(BetVisite::getLotId)
                .filter(lotId -> lotId != null && !lotId.isBlank())
                .distinct()
                .collect(Collectors.toList());
        if (lotIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<BetVisiteSortie> sorties = betVisiteSortieRepository.findByLotIdIn(lotIds);
        sorties.sort(Comparator.comparing(
                BetVisiteSortie::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())
        ).reversed());
        return sorties;
    }
}
