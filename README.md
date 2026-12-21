# TP 15 — Gestion des comptes avec GraphQL

![Création d’un compte courant dans GraphiQL](images/save-compte.jpg)

La mutation `saveCompte` crée un compte courant avec un solde de 1 500.

![Liste des comptes dans GraphiQL](images/all-comptes.jpg)

La requête `allComptes` affiche les comptes enregistrés avec leur identifiant, leur solde, leur date de création et leur type.

![Interface GraphiQL connectée au serveur Spring Boot](images/graphiql-live.png)

L'interface GraphiQL interactive exposée sur `/graphiql` permet d'exécuter les requêtes et mutations sur les comptes et transactions.

![Console H2 de la base banque](images/h2-console.png)

La console H2 accessible sur `/h2-console` donne accès à la base en mémoire `jdbc:h2:mem:banque`.

![Transactions et statistiques GraphQL](images/transactions-graphql.png)

Les mutations `addTransaction` et les requêtes `compteTransactions` et `transactionStats` enregistrent et agrègent les dépôts et retraits via `/graphql`.
