package sn.sunucredit.application;

import sn.sunucredit.domain.entity.DemandeCredit;
import sn.sunucredit.domain.valueobject.Duree;
import sn.sunucredit.domain.valueobject.Montant;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class ImportateurFluxCredit {

    private static final Logger LOG = Logger.getLogger(ImportateurFluxCredit.class.getName());
    private static final int NB_COLONNES_ATTENDUES = 4;
    private static final String SEPARATEUR_LIGNE = ";";
    private static final String SEPARATEUR_GARANTIE = ",";

    /**
     * Traite un flux de lignes brutes et retourne uniquement les demandes valides.
     * Les lignes corrompues sont ignorées sans interrompre le traitement.
     *
     * @param lignesBrutes flux de lignes texte brutes
     * @return liste de DemandeCredit valides
     */
    public List<DemandeCredit> traiterFlux(Stream<String> lignesBrutes) {
        return lignesBrutes
                .filter(ligne -> ligne != null && !ligne.isBlank())
                .map(this::parserligne)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    /**
     * Tente de construire une DemandeCredit depuis une ligne brute.
     * Retourne Optional.empty() si la ligne est corrompue ou invalide.
     */
    private Optional<DemandeCredit> parserligne(String ligne) {
        try {
            String[] colonnes = ligne.split(SEPARATEUR_LIGNE);

            return Optional.of(colonnes)
                    .filter(c -> c.length >= NB_COLONNES_ATTENDUES)
                    .map(this::construireDemande);

        } catch (Exception e) {
            LOG.warning("Ligne ignorée [" + ligne + "] - Raison : " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Construit la DemandeCredit à partir des colonnes déjà découpées.
     * Toute exception remonte pour être capturée dans parserligne().
     */
    private DemandeCredit construireDemande(String[] colonnes) {
        String idClient  = colonnes[0].trim();
        Montant montant  = new Montant(new BigDecimal(colonnes[1].trim()));
        Duree   duree    = new Duree(Integer.parseInt(colonnes[2].trim()));

        DemandeCredit demande = new DemandeCredit(idClient, montant, duree);

        Arrays.stream(colonnes[3].split(SEPARATEUR_GARANTIE))
                .map(String::trim)
                .filter(g -> !g.isBlank())
                .forEach(demande::ajouterDocument);

        return demande;
    }
}
