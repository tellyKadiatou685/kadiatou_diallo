package sn.sunucredit.domain.valueobject;

import sn.sunucredit.domain.exception.DureeInvalideException;

public final class Duree {

    private static final int MIN = 3;
    private static final int MAX = 60;

    private final int mois;

    public Duree(int mois) {
        if (mois < MIN || mois > MAX) {
            throw new DureeInvalideException("La durée doit être entre 3 et 60 mois.");
        }
        this.mois = mois;
    }

    public int getMois() {
        return mois;
    }

    @Override
    public String toString() {
        return mois + " mois";
    }
}
