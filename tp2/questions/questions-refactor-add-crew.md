# Questions sur le réusinage de l'ajout de membres d'équipage (Seulement pour IFT-6006)

En lien avec l'exercice [Réusiner l'ajout de membres d'équipage](../exercices/exercice-refactor-add-crew.md).

### 1. Expliquer les modifications apportées en vous appuyant sur les principes SOLID+T et les concepts vus en classe. (environ 150-200 mots)

On a réusiné l’ajout de membres d’équipage en recentrant les responsabilités et en appliquant SOLID+T. SRP : création d’un VO immuable EmployeeId qui encapsule la règle de format (AAA999) ; la classe Cruise se limite à ses invariants (unicité, réservation cabine). OCP : si le format change, on modifie le VO sans toucher au service, au contrôleur ni à l’agrégat. LSP : CrewMember reste un Traveler, mais le domaine interdit ses activités/badges, préservant un comportement cohérent des sous-types. ISP : interfaces compactes (CruiseRepository, PlanetValidator), pas de contrats “fourre-tout”. DIP : la ressource REST dépend d’abstractions et délègue au service, qui dit à l’agrégat quoi faire. Tell, Don’t Ask : Cruise.addCrewMember(...) réalise la validation via le VO et réserve la cabine STANDARD sans exposer la map interne ni CabinAvailabilities. Robustesse : suppression des listes de badges null pour CrewMember. Tests : couverture du VO, des cas d’unicité/format et du flux service->domaine. Résultat : invariants centralisés, couplage réduit, meilleure testabilité et évolution sûre.

### 2. Expliquer pourquoi vous avez choisi de garder l'héritage entre CrewMember et Traveler (ou de ne pas le garder). (environ 100-150 mots)

On a choisi de garder l’héritage CrewMember extends Traveler pour trois raisons principales.

- Facteurs communs réels : on réutilise TravelerName, la catégorie (CREW_MEMBER), la cartographie JPA (SINGLE_TABLE) et les projections existantes — moins de duplication, meilleure cohérence (SRP).

- Polymorphisme contrôlé : on bénéficie d’un modèle uniforme “personne à bord”, tout en verrouillant les invariants métier : CrewMember n’obtient pas de badges et ne peut pas réserver d’activités (méthode surchargée qui interdit l’opération). Le contexte empêche en pratique son passage dans les flux “booking”, préservant la substituabilité utile (LSP en contexte).

- Évolutivité : si de nouvelles règles communes/affichages arrivent, elles se factorisent au niveau Traveler (OCP).

En bref, l’héritage maximise la réutilisation et la lisibilité tout en gardant des règles métier strictes côté agrégat pour éviter les usages interdits.