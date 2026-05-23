package sn.sunucredit.domain.repository;

import sn.sunucredit.domain.entity.DemandeCredit;

import java.util.List;
import java.util.Optional;

public interface DemandeCreditRepository {

    void sauvegarder(DemandeCredit demande);

    Optional<DemandeCredit> trouverParId(String idDemande);

    List<DemandeCredit> trouverParIdClient(String idClient);

    List<DemandeCredit> trouverToutes();
}
