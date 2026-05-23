# Audit du Code - SunuCredit

## Partie 1 : Analyse Critique du Code Existant

---

## Question 1 : Héritage et principe de Liskov

`DemandeCredit` hérite de `CompteClient`, ce qui est une erreur de modélisation.

Un compte client et une demande de crédit sont deux choses différentes. Une demande de crédit **n'est pas** un compte client, elle est simplement **liée à** un compte client. On confond ici une relation "EST UN" (héritage) avec une relation "A UN" (composition).

Le principe de Liskov dit que si B hérite de A, alors partout où on utilise A, on doit pouvoir mettre B sans que le programme casse. Ici, remplacer un `CompteClient` par une `DemandeCredit` n'a aucun sens métier.

La bonne approche : `DemandeCredit` doit avoir un **attribut** de type `CompteClient` (composition), pas en hériter.

---

## Question 2 : Fuite d'abstraction sur getDocumentsGarantie()

```java
public List<String> getDocumentsGarantie() {
    return this.documentsGarantie; // retourne la liste interne directement
}
```

Cette méthode retourne la **référence directe** vers la liste interne. N'importe qui peut donc modifier la liste sans passer par les règles métier de la classe.

Exemple concret : un développeur peut écrire cela depuis l'extérieur :

```java
demande.getDocumentsGarantie().clear(); // vide tous les documents
demande.getDocumentsGarantie().add("faux_document.pdf"); // ajoute n'importe quoi
```

Résultat : la demande se retrouve avec des documents corrompus, sans que la classe `DemandeCredit` le sache ou puisse l'empêcher. L'encapsulation est complètement détruite.

La correction : retourner une copie non modifiable de la liste.

```java
public List<String> getDocumentsGarantie() {
    return Collections.unmodifiableList(this.documentsGarantie);
}
```

---

## Question 3 : Obsession des primitifs

### 3a) Le problème avec double pour les montants

Le type `double` utilise la virgule flottante binaire. Il ne peut pas représenter exactement certains nombres décimaux.

Exemple :
```java
double montant = 0.1 + 0.2;
// Résultat réel : 0.30000000000000004
```

Dans le domaine bancaire, ce genre d'erreur est inacceptable. On doit utiliser `BigDecimal` qui garantit une précision exacte sur les calculs décimaux.

```java
BigDecimal montant = new BigDecimal("150000.00");
BigDecimal frais = montant.multiply(new BigDecimal("0.02"));
```

### 3b) Le problème avec String pour le statut

Utiliser `String` pour le statut permet d'écrire n'importe quoi :

```java
demande.setStatut("valide");     // faute de casse
demande.setStatut("ACCEPTE");    // valeur inventée
demande.setStatut("EN_COURS");   // valeur qui n'existe pas
```

Il n'y a aucun contrôle sur les transitions d'état. Rien n'empêche de passer directement de "NOUVEAU" à "REJETE" en sautant l'étape "EN_ANALYSE".

En DDD, on utilise une **énumération** pour les statuts, et on encapsule les transitions dans l'entité elle-même :

```java
public enum StatutDemande {
    NOUVEAU, EN_ANALYSE, VALIDE, REJETE;
}
```

Ainsi le compilateur rejette toute valeur invalide, et on peut contrôler quelles transitions sont autorisées.

---

## Question 4 : Modèle anémique vs modèle riche

Actuellement, `AnalyseCreditService` fait tout : il vérifie les documents, calcule les frais, et décide du statut. La classe `DemandeCredit` est vide de logique.

C'est un **modèle anémique** : les classes de données n'ont que des getters/setters, et toute la logique est dans les services.

En passant à un **modèle riche** (DDD), voici ce qui change :

| Logique | Doit aller dans |
|---|---|
| Vérifier si les documents suffisent | `DemandeCredit.aAssezDeDocuments()` |
| Calculer les frais de dossier | `DemandeCredit.calculerFraisDossier()` |
| Calculer le montant total | `DemandeCredit.calculerMontantTotal()` |
| Changer le statut avec validation | `DemandeCredit.valider()` / `DemandeCredit.rejeter()` |

Le service `AnalyseCreditService` ne doit plus contenir ces calculs. Son seul rôle devient d'**orchestrer** : appeler les méthodes de l'entité et coordonner avec d'autres services si besoin.

```java
// Exemple de modèle riche
public class DemandeCredit {

    public boolean aAssezDeDocuments() {
        return this.documentsGarantie.size() >= 2;
    }

    public BigDecimal calculerFraisDossier() {
        return this.montant.multiply(new BigDecimal("0.02"));
    }

    public void valider() {
        if (this.statut != StatutDemande.EN_ANALYSE) {
            throw new IllegalStateException("Transition de statut invalide");
        }
        this.statut = StatutDemande.VALIDE;
    }
}
```

Ainsi la logique métier est au même endroit que les données qu'elle concerne, ce qui est le but du DDD.

---

*Audit réalisé dans le cadre du projet SunuCredit*
