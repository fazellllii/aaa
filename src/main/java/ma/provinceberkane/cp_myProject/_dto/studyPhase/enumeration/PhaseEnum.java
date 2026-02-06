package ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration;

public enum PhaseEnum {
    LAUNCH("launch"),
    PLANNING("planning"),
    FOLLOWED("followed"),
    PROGRAMING("programing"),
    STUDY("study");
    public final String name;

    PhaseEnum(String name) {
        this.name = name;
    }
}
