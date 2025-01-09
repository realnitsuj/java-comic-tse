# Info11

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
