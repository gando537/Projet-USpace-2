# Questions sur la mise en place de Hibernate et H2 (Seulement pour IFT-6006)

En lien avec l'exercice [Mettre en place Hibernate avec une base de données H2](../exercices/exercice-hibernate-h2.md).

### 1. Expliquer pourquoi votre implémentation de l'accès aux données avec Hibernate respecte le DIP.

Voici en quoi notre mise en place respecte le DIP (Dependency Inversion Principle) :
- Modules de haut niveau => abstractions : les couches « application » (services) et « API » (resources) ne dépendent pas d’Hibernate ni d’une base concrète. Elles ne connaissent que l’interface CruiseRepository. Toute la logique métier parle à une abstraction.
- Modules de bas niveau => mêmes abstractions : l’implémentation HibernateCruiseRepository est un détail technique (accès DB) qui implémente cette abstraction. Le code Hibernate (sessions, transactions) reste encapsulé derrière le contrat CruiseRepository.
- Inversion du contrôle : la sélection de l’implémentation concrète est déplacée hors des modules métiers, via l’injection de dépendances (HK2/Jersey). Le binder ApplicationBinder fait le bind(HibernateCruiseRepository).to(CruiseRepository), ce qui réalise l’inversion : le wiring est externe.
- Remplaçabilité / testabilité : on peut substituer InMemoryCruiseRepository en tests (ou une fausse implémentation) sans changer une ligne dans les services. Les services ne changent pas si l’on passe d’H2 à Postgres : seul le binding/config Hibernate évolue.
- Séparation des responsabilités : les détails ORM (HibernateUtil, hibernate.cfg.xml) ne fuient pas vers le domaine ou l’application ; ils restent confinés à l’infrastructure, garantissant un couplage minimal et le respect du DIP.





