# Questions sur la nouvelle fonctionnalité: Ajouter un compte utilisateur (Seulement pour IFT-6006)

En lien avec l'exercice [Ajouter un compte utilisateur](../exercices/exercice-feature-account.md).

### 1. Expliquer pourquoi votre implémentation respecte le DIP.

Voici en quoi notre implémentation respecte le DIP (Dependency Inversion Principle) : 

• Modules haut-niveau ==> abstractions : BookingService, AccountService, PlanetService, etc., ne dépendent pas de classes concrètes mais d’interfaces (p. ex. CruiseRepository, AccountRepository, BookingCostCalculator). Les dépendances sont injectées par constructeur, ce qui évite tout couplage à des implémentations spécifiques.

• Détails ==> abstractions : Les implémentations « détails » (Hibernate ou InMemory) réalisent ces interfaces et sont branchées via la configuration HK2/Jersey. Le choix du stockage (H2/Hibernate vs mémoire) n’affecte ni le domaine ni l’application.

• Domain pur : Les entités/VO (Booking, Account, CruiseDateTime, AccountUsername, etc.) ne connaissent ni Hibernate ni l’API. Les validations et règles sont encapsulées dans le domaine, indépendantes des couches techniques.

• Stratégies interchangeables : Le calcul du coût est une stratégie (BookingCostCalculator) injectée ; on peut en substituer une autre (ou changer les tarifs/le pourcentage de surcharge) sans toucher aux services.

• Assemblers et Validators : Le mapping (DTO <=> domaine) et la validation sont isolés (*Assembler, *Validator), réduisant le couplage entre API et domaine.

Résultat : les services restent stables et testables, tandis que les détails techniques (persistance, mapping, stratégies) peuvent évoluer ou être remplacés sans modifier la logique métier.