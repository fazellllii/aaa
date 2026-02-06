package ma.provinceberkane.cp_myProject.ficheTechnique;


import reactor.core.publisher.Mono;

public interface FicheTechniqueService  {
    Mono<Object> getFicheTechniqueDto(String Lotid);
}
