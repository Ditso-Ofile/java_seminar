# CityScope

A responsive website about the towns of Hungary, built with Java, Spring Boot, Spring Security, Thymeleaf, Spring Data JPA, Chart.js and a JSON REST API.

**Theme:** [Grayscale](https://startbootstrap.com/theme/grayscale) by Start Bootstrap — a free, responsive Bootstrap 5 theme (MIT License). Files: `static/css/grayscale.css`, `static/js/grayscale.js`, `static/assets/img/`. CityScope's own additions are in `static/css/site.css`. It uses the **Towns** database from the course's database collection (tables: counties, towns, populations).

The project was developed from the lecturer's AUTHENTICATION lesson solution and adapted to the Towns database.

**Live site:** http://rivendell.nje.hu:9443/hh0duu/

## The Towns database
| Table | Columns | Notes |
|---|---|---|
| counties | id, cname | 19 counties and Budapest |
| towns | id, tname, countyid, countyseat, countylevel | every town and the districts of Budapest; `countyid` → counties.id |
| populations | townid, ryear, women, total | key is (townid, ryear); `townid` → towns.id |

The original data files are in `src/main/resources/data/`. On first start, `DataInitializer` imports them into the database (20 counties, 368 towns, 6 259 population rows).

## Features
- Home page with statistics and the five largest towns
- Database page: counties, towns (filter by county) and populations (choose a year) — three related tables read with Spring Data repositories
- Contact form with server-side validation, saved to the database
- Messages page for logged-in users, newest message first, with sending time
- Chart page with Chart.js: towns per county, and total town population by year
- Admin-only CRUD for towns (deleting a town also deletes its population rows)
- Registration, login, logout with BCrypt passwords and three roles: visitor, registered user, admin
- REST API for towns

## Roles
| Role | Can use |
|---|---|
| Visitor (not logged in) | Home, Database, Contact, Chart, REST API (GET), Login, Register |
| Registered user | everything above plus Messages |
| Admin | everything above plus CRUD and REST API POST/PUT/DELETE |

Admin username: `cityadmin`. The password is not in the repository: it is read from `application-secret.properties` (see below). It is given in the PDF documentation.

## Requirements
- JDK 21 or newer (also runs on JDK 25)
- Maven wrapper included (`mvnw`, `mvnw.cmd`)
- Internet access on the first build (dependencies) and for the fonts, icons, Bootstrap JS and Chart.js

## Passwords (not on GitHub)
Copy `src/main/resources/application-secret.properties.example` to `application-secret.properties` in the same folder and fill in the database password and the admin password. The file is listed in `.gitignore`, so it is never committed, but Maven packs it into the WAR, so the server gets it.

## Configuration
| File | Used for |
|---|---|
| `src/main/resources/application.properties` | default: MySQL on rivendell.nje.hu (the WAR uses this) |
| `src/main/resources/application-local.properties` | `local` profile: in-memory H2 on your own machine |
| `src/test/resources/application.properties` | tests: in-memory H2, so the build works without MySQL |

## Run locally
1. Open the project folder in VS Code.
2. Run `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"` (or double-click `run-cityscope.bat`)
3. Open http://localhost:8080

## Build the WAR for the server
`.\mvnw.cmd clean package`

Output: `target/hh0duu.war`. Copy it to `/opt/tomcat/webapps` on rivendell.nje.hu with WinSCP. On first start it creates the tables in the `hh0duu` MySQL database and imports the Towns data.

## REST API
| Method | URL | Description |
|---|---|---|
| GET | `/api/towns` | list all towns |
| GET | `/api/towns/{id}` | one town |
| GET | `/api/towns/{id}/populations` | population history of one town |
| POST | `/api/towns` | create a town (admin) |
| PUT | `/api/towns/{id}` | update a town (admin) |
| DELETE | `/api/towns/{id}` | delete a town and its population rows (admin) |
| GET | `/api/chart/towns-by-county` | chart data |
| GET | `/api/chart/population-by-year` | chart data |
| GET | `/api/chart/population-by-county?year=2019` | chart data |

Example with cURL:

```
curl -i http://localhost:8080/api/towns
curl -i http://localhost:8080/api/towns/8
curl -i http://localhost:8080/api/towns/8/populations
curl -i -u cityadmin:PASSWORD -X POST http://localhost:8080/api/towns -H "Content-Type: application/json" -d "{\"tname\":\"Example Town\",\"county\":{\"id\":7},\"countyseat\":false,\"countylevel\":false}"
```

## Author
Mogajene Ditso Ofile (Neptun: HH0DUU)
