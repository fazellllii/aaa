package ma.provinceberkane.cp_myProject.BetVisite.controller;

import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ma.provinceberkane.cp_myProject.BetVisite.dto.ConfirmVisiteResponse;
import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisite;
import ma.provinceberkane.cp_myProject.BetVisite.entity.BetVisiteSortie;
import ma.provinceberkane.cp_myProject.BetVisite.service.BetVisiteService;
import ma.provinceberkane.cp_myProject._exception.ItemNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/s-launching-phase/bet-visites")
@RequiredArgsConstructor
@Tag(name = "BetVisite", description = "APIs for BetVisite")
public class BetVisiteController {

    private final BetVisiteService betVisiteService;

    @GetMapping("/by-bet-user-id/{betUserId}")
    @Operation(summary = "Get BetVisite by betUserId", description = "Return all BetVisite rows for the given betUserId.")
    public ResponseEntity<List<BetVisite>> getByBetUserId(@PathVariable String betUserId) {
        return ResponseEntity.ok(betVisiteService.getVisitesByBetUserId(betUserId));
    }

    @GetMapping("/sorties/by-bet-user-id/{betUserId}")
    @Operation(summary = "Get sorties by BET user ID", description = "Return sorties for lots linked to the BET user.")
    public ResponseEntity<List<BetVisiteSortie>> getSortiesByBetUserId(@PathVariable String betUserId) {
        return ResponseEntity.ok(betVisiteService.getSortiesByBetUserId(betUserId));
    }

    @PutMapping("/confirm/{visiteId}")
    @Operation(summary = "Confirm a BetVisite", description = "Set status to CONFIRMED and confirmedAt to now.")
    public ResponseEntity<ConfirmVisiteResponse> confirmVisite(@PathVariable String visiteId) {
        try {
            BetVisite visite = betVisiteService.confirmVisite(visiteId);
            return ResponseEntity.ok(new ConfirmVisiteResponse(
                    visite.getId(),
                    visite.getStatus(),
                    visite.getConfirmedAt(),
                    "Visite confirmed"
            ));
        } catch (ItemNotFoundException ex) {
            return ResponseEntity.status(404)
                    .body(new ConfirmVisiteResponse(visiteId, null, null, ex.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException ex) {
            return ResponseEntity.status(400)
                    .body(new ConfirmVisiteResponse(visiteId, null, null, ex.getMessage()));
        }
    }
}
