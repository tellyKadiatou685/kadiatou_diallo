package sn.sunucredit.domain.valueobject;

import sn.sunucredit.domain.exception.MontantInvalideException;
import java.math.BigDecimal;

public final class Montant {

    private static final BigDecimal MIN = new BigDecimal("50000");
    private static final BigDecimal MAX = new BigDecimal("5000000");

    private final BigDecimal valeur;

    public Montant(BigDecimal valeur) {
        if (valeur == null || valeur.compareTo(MIN) < 0 || valeur.compareTo(MAX) > 0) {
            throw new MontantInvalideException("Le montant doit être entre 50 000 et 5 000 000 FCFA.");
        }
        this.valeur = valeur;
    }

    public BigDecimal getValeur() {
        return valeur;
    }

    public Montant calculerFraisDossier() {
        return new Montant(valeur.multiply(new BigDecimal("0.02")));
    }

    public Montant ajouterFrais() {
        BigDecimal frais = valeur.multiply(new BigDecimal("0.02"));
        return new Montant(valeur.add(frais));
    }

    @Override
    public String toString() {
        return valeur + " FCFA";
    }
}
