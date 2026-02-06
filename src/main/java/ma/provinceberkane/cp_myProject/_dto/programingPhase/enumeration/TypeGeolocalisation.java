package ma.provinceberkane.cp_myProject._dto.programingPhase.enumeration;

public enum TypeGeolocalisation {
    POINT,
    NULL,
    LINEAR






//    POINT("POINT"),
//    LINEAR("LINEAR");
//
//    private final String displayName;
//
//    TypeGeolocalisation(String displayName) {
//        this.displayName = displayName;
//    }
//
//    @JsonValue
//    public String getDisplayName() {
//        return displayName;
//    }
//
//    // Méthode personnalisée pour gérer les valeurs inattendues comme "NULL"
//    @JsonCreator
//    public static TypeGeolocalisation fromValue(String value) {
//        // Vérifier si la valeur est null ou "NULL" et retourner null ou une valeur par défaut
//        if (value == null || "NULL".equalsIgnoreCase(value)) {
//            return null;  // Vous pouvez retourner une valeur par défaut si souhaité
//        }
//        // Retourner la valeur de l'énumération correspondante
//        for (TypeGeolocalisation type : values()) {
//            if (type.getDisplayName().equalsIgnoreCase(value)) {
//                return type;
//            }
//        }
//        throw new IllegalArgumentException("Valeur non supportée : " + value);
//    }
}

