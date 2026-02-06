package ma.provinceberkane.cp_myProject.ficheTechnique;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.FicheTechniqueDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/cp-my-project/fiche-technique")
@RequiredArgsConstructor
public class FicheTechniqueController {
    private final FicheTechniqueService ficheTechniqueService;
    @Operation(summary = "Get Fiche Technique by lot ID", description = "Get Fiche Technique by lot ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = FicheTechniqueDto.class)))

    @GetMapping("/get-Fiche-technique-by-lot-id/{id}")
    public Mono<Object> getFicheTechniqueDto(
            @Parameter(description = "ID of the lot", required = true)
            @PathVariable String id
    ){
            return ficheTechniqueService.getFicheTechniqueDto(id);
    }
}
