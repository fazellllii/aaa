package ma.provinceberkane.cp_myProject.BetVisite.service;

import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisite;
import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisiteSortie;
import java.util.List;

public interface BetVisiteService {
    List<BetVisite> getVisitesByBetUserId(String betUserId);

    BetVisite confirmVisite(String visiteId);

    List<BetVisiteSortie> getSortiesByBetUserId(String betUserId);
}
