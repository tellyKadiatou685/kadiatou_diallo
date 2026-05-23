package sn.sunucredit.domain.enums;

public enum StatutDemande {
    NOUVEAU,
    EN_ANALYSE,
    VALIDE,
    REJETE;

    public boolean estFinal() {
        return this == VALIDE || this == REJETE;
    }
}
