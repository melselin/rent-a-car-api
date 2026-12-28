# Rent a car

[![build](https://github.com/melselin/rent-a-car-api/actions/workflows/build.yml/badge.svg)](https://github.com/melselin/rent-a-car-api/actions/workflows/build.yml)

A car rental company, from the website to the database: customers look for a car that is free on their dates and book it, and the staff looks after the fleet.

- [`web`](web): the website, in React with Redux, in English, French and Turkish
- [`api`](api): the API, in Java 21 and Spring Boot, with PostgreSQL

**[Try the website](https://melselin.github.io/rent-a-car-demo/)** as a mockup. It is the same website, but the answers come from sample data in your browser, so nothing is booked.

## Start it

You need Docker.

1. Copy `.env.example` to `.env` and replace every `change_me`.
2. Run `docker compose up --build`.
3. Open http://localhost:8080 for the website, or http://localhost:8081/swagger-ui.html to try every request of the API.

`./try-it.sh` goes through a whole booking from the command line, including the one that has to fail.

To work on the website alone, run `npm install` and `npm run mockup` in `web`. It needs no server. `npm run dev` does the same against a running API.

## What it does

| Who | Can |
| --- | --- |
| Everyone | search cars by brand, model, colour and dates |
| Customers | register, sign in, book a car, see and cancel their own rentals |
| Admins (API only) | manage cars, brands, colours, departments and employees, see all customers and rentals, and choose who hands over a car |

The rules of a rental:

- The same car is never booked twice on the same day.
- The first and the last day both count, and the server works out the price.
- A rental keeps the price of the day it was booked, even if the car gets more expensive later.
- It can be cancelled until the day before it starts. The days are free again, and the rental stays in the history.
- Customers must be 18 or older.
- Customers pay at the desk. The website never asks for a card number.

## No double bookings

Checking the dates and then saving is not enough: two people can check at the same moment, and both see a free car. So there are two locks on the door.

1. [`RentalService`](api/src/main/java/com/melselin/rentacar/services/RentalService.java) locks the car's row before it looks at the dates. The second person waits, looks again, and gets a clear answer: `409`, already taken.
2. The [table itself](api/src/main/resources/db/migration/V1__create_tables.sql) has an exclusion constraint, so PostgreSQL refuses overlapping dates no matter which code writes them.

[One test](api/src/test/java/com/melselin/rentacar/RentACarApiTest.java) sends twenty bookings for the same car at once and expects one `201` and nineteen `409`.

## Where things are

| Folder | What is in it |
| --- | --- |
| [`web/src/pages`](web/src/pages) | the pages of the website |
| [`web/src/components`](web/src/components) | the parts they are made of |
| [`web/src/api`](web/src/api) | the requests to the API, and the sample data of the mockup |
| [`web/src/locales`](web/src/locales) | the texts in three languages |
| [`controllers`](api/src/main/java/com/melselin/rentacar/controllers) | the addresses of the API |
| [`services`](api/src/main/java/com/melselin/rentacar/services) | the rules |
| [`repositories`](api/src/main/java/com/melselin/rentacar/repositories) | the questions asked to the database |
| [`entities`](api/src/main/java/com/melselin/rentacar/entities) | the tables as Java classes |
| [`dtos`](api/src/main/java/com/melselin/rentacar/dtos) | what goes in and what comes out |
| [`core`](api/src/main/java/com/melselin/rentacar/core) | signing in, and one shape for every error |
| [`db/migration`](api/src/main/resources/db/migration) | the tables, created by Flyway |

## Tests

- `./mvnw verify` in `api` sends real requests to the whole API, with a real PostgreSQL that Testcontainers starts in Docker.
- `npm run e2e` in `web` opens a browser, registers a customer, books a car and cancels it. It needs `docker compose up`.

GitHub runs both on every push, and goes through `try-it.sh` as well.

## Who made it

It started at the Istanbul Kodluyor Java and React bootcamp, in the winter of 2023.

- The website was designed and first built by a team of four: [Nursel Demirkıran](https://github.com/nurseld), [Melisa Selin Welfringer](https://github.com/melselin), [Adem Furkan Kavuş](https://github.com/adem24077) and [Enes Yetgin](https://github.com/enyetgin). The [original](https://github.com/melselin/RentACar-Frontend) has all of their work.
- In December 2026 I rebuilt the API, and fitted the website to it: new requests, sign-in, "My rentals", French, and phone screens.
