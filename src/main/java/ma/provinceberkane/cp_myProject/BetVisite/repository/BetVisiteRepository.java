package ma.provinceberkane.cp_myProject.BetVisite.repository;

import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisite;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface BetVisiteRepository extends MongoRepository<BetVisite, String> {
    @Query("{ 'bet_user_id': ?0 }")
    List<BetVisite> findByBetUserId(String betUserId);
}
