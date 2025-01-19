# Projet informatique de parcours - Groupe 11 🎓

Le but de ce projet est de faire une application Java pour les **fans de comics**, qui souhaitent obtenir des informations sur les comics 📚

Il s'agit d'un outil de recherche, de visualisation, de gestion et de recommandation de comics, basé sur [ComicVine](https://comicvine.gamespot.com/api/) 🔎

Notre produit propose une interface de recherche avancée d’informations sur les comics, ainsi que la possibilité de s’inscrire pour gérer sa propre collection 🦸

## Installation ⚒️

### Prérequis 📦

Avant de télécharger notre application, vous devez avoir **Java 21** ou version ultérieure installé. Vous pouvez trouvez les instructions adaptées à votre plateforme sur le site officiel de Java : <https://www.java.com/fr/download/>**.**

### Téléchargement et exécution ⚡

<!--
Vous pouvez trouver la dernière version de notre application dans l'onglet `Releases` de GitLab, accessible [ici](https://devops.telecomste.fr/prinfo/2024-25/info11/-/releases). Veuillez à bien sélectionner le fichier nommé `*.jar`.
-->

Notre application est disponible sous forme de fichier `*.jar`.

Si Java est correctement installé, exécuter le fichier devrait lancé l'application.

Si ce n'est pas le cas, en ligne de commande :

```bash
java -jar /path/to/app.jar
```

<!--

## Documents associés 📝

Les rapports envoyés tout au long du projet à l'expert Java, au Coach Scrum et au Product Owner sont disponibles dans l'onglet `Releases`, sous forme d'archive éponyme.  
L'indice d'éco-responsabilité du produit est également disponible dans cet onglet, sous forme d'un PDF.

-->

## Technologies utilisées 🧰

Notre application utilise :

- [Java](https://dev.java) ☕
  :   Langage de programmation dans lequel nous avons tout programmé.

- [Swing](https://docs.oracle.com/javase/8/docs/technotes/guides/swing/) 💃
  :   Framework qui nous permet de faire toute la partie graphique du produit.

- [ComicVine](https://comicvine.gamespot.com/api/) 🕵️
  :   Pour accéder à toutes les données concernant les comics, via leur **API**.

- [Hibernate](https://hibernate.org/) 🐻
  :   Framework pour manipuler une base données simplement en Java, fait directement le mapping avec **SQLite**.

- [Spring](https://spring.io/) 🌿
  :   Framework qui nous permet de mettre en place un serveur local, ce qui simplifie nettement la communication avec la base de données.

## Notre équipe 👷

- Mohammad ALSAYYED AHMAD
- Justin BOSSARD
- Louis DUFRESNE
- Salma SAJRA
- Julien TARNET


<!--
# Work done

## Backend

### Important notes
- Install [IntelliJ IDEA CE (Community Edition)](https://www.jetbrains.com/idea/download/?section=windows#:~:text=free%20to%20use-,IntelliJ%20IDEA%20Community%20Edition,-The%20IDE%20for)
- Install [Git](https://git-scm.com/downloads) 
- Create a feature branch on GitLab (created from **develop**!)
- Clone the project
```bash
git clone https://devops.telecomste.fr/prinfo/2024-25/info11.git
```
- Checkout on your feature branch
```bash
git checkout MY_FEATURE_BRANCH
```
- Open the folder **backend** on IntelliJ IDEA CE
- Run the project & you are ready to use this awesome backend!


### Let's install Spring Boot: beginning of a long story!
- Init a Maven (build and dependencies management) / Spring Boot 3 project with [Spring Initializr](https://start.spring.io/)
- Add some required Maven dependencies
  - Spring Boot Starter test (JUnit)
  - Spring Boot Starter Web (API)
  - Spring Boot Starter Data JPA (ORM)
  - Xerial SQLite JDBC (SQLite driver)
  - Hibernate Community Dialects (dialects for SQLite driver)
  - Faker (mock fake data)

### Let's start with some basic Spring Boot manipulations

- Create a Comic model for our ORM
  - Annotate it with **@Entity**
- Create a Comic repository to store our Comic objects
  - Annotate it with **@Repository**
- Create a Comic service to expose operations with the Comic repository
  - Create an interface
  - Create a class which implements the interface and annotate it with **Service**
- Create a Comic controller to expose REST APIs based on Comic service

<br>

| Méthode HTTP | Endpoint     | Description                     |
|--------------|--------------|---------------------------------|
| GET          | /comics      | Retrieve all comics             |
| GET          | /comics/{id} | Find a comic with a given id    |
| POST         | /comics      | Create a comic with a JSON body |

<br>

# TODO

## Frontend
- Create a feature branch for frontend (based on **develop**)
- Init a Java Swing project
- Study how to query REST APIs of the backend
- After studied how to query APIs with Swing, retrive all the comics at **http://localhost:8080/comics**
- Then, display all the comics and make possible to display the information of a given comic based on its ID by querying **http://localhost:8080/comics/{id}**

## Contributors

- Justin BOSSARD
- Mohammad ALSAYYED AHMAD
- Salma SAJRA
- Louis DUFRESNE
- Julien TARNET

-->
