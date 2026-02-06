package ma.provinceberkane.cp_myProject.BetVisite.repository;

import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisiteSortie;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface BetVisiteSortieRepository extends MongoRepository<BetVisiteSortie, String> {
    @Query("{ 'lot_id': { $in: ?0 } }")
    List<BetVisiteSortie> findByLotIdIn(List<String> lotIds);
}
