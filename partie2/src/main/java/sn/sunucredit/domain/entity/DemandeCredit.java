package sn.sunucredit.domain.entity;

import sn.sunucredit.domain.enums.StatutDemande;
import sn.sunucredit.domain.exception.TransitionStatutException;
import sn.sunucredit.domain.valueobject.Duree;
import sn.sunucredit.domain.valueobject.Montant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class DemandeCredit {

    private final String idDemande;
    private final String idClient;
    private final Montant montant;
    private final Duree duree;
    private final List<String> documentsGarantie;
    private StatutDemande statut;

    public DemandeCredit(String idClient, Montant montant, Duree duree) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("L'identifiant client est obligatoire.");
        }
        this.idDemande = UUID.randomUUID().toString();
        this.idClient = idClient;
        this.montant = montant;
        this.duree = duree;
        this.documentsGarantie = new ArrayList<>();
        this.statut = StatutDemande.NOUVEAU;
    }

    public void ajouterDocument(String nomDocument) {
        if (nomDocument == null || nomDocument.isBlank()) {
            throw new IllegalArgumentException("Le nom du document ne peut pas être vide.");
        }
        if (statut.estFinal()) {
            throw new TransitionStatutException("Impossible d'ajouter un document sur une demande finalisée.");
        }
        this.documentsGarantie.add(nomDocument);
    }

    public void passerEnAnalyse() {
        if (this.statut != StatutDemande.NOUVEAU) {
            throw new TransitionStatutException("La demande doit être à l'état NOUVEAU pour passer en analyse.");
        }
        if (this.documentsGarantie.size() < 2) {
            throw new TransitionStatutException("Il faut au moins 2 documents de garantie pour analyser la demande.");
        }
        this.statut = StatutDemande.EN_ANALYSE;
    }

    public void valider() {
        if (this.statut != StatutDemande.EN_ANALYSE) {
            throw new TransitionStatutException("La demande doit être EN_ANALYSE pour être validée.");
        }
        this.statut = StatutDemande.VALIDE;
    }

    public void rejeter() {
        if (this.statut != StatutDemande.EN_ANALYSE) {
            throw new TransitionStatutException("La demande doit être EN_ANALYSE pour être rejetée.");
        }
        this.statut = StatutDemande.REJETE;
    }

    // Getters en lecture seule
    public String getIdDemande()                  { return idDemande; }
    public String getIdClient()                   { return idClient; }
    public Montant getMontant()                   { return montant; }
    public Duree getDuree()                       { return duree; }
    public StatutDemande getStatut()              { return statut; }

    public List<String> getDocumentsGarantie() {
        return Collections.unmodifiableList(documentsGarantie);
    }
}
