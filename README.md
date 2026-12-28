# Rent a car

[![build](https://github.com/melselin/rent-a-car-api/actions/workflows/build.yml/badge.svg)](https://github.com/melselin/rent-a-car-api/actions/workflows/build.yml)

The API of a car rental company: customers look for a car that is free on their dates and book it, and the staff looks after the fleet.

Built with Java 21, Spring Boot, PostgreSQL and Docker.

## Start it

You need Docker.

1. Copy `.env.example` to `.env` and replace every `change_me`.
2. Run `docker compose up --build`.
3. Open http://localhost:8081/swagger-ui.html, where every request can be tried in the browser.

`./try-it.sh` goes through a whole booking from the command line, including the one that has to fail.

## What it does

| Who | Can |
| --- | --- |
| Everyone | search cars by brand, colour and dates, and see when a car is taken |
| Customers | register, sign in, book a car, see and cancel their own rentals |
| Admins | manage cars, brands, colours, departments and employees, see all customers and rentals, and choose who hands over a car |

The rules of a rental:

- The same car is never booked twice on the same day.
- The first and the last day both count, and the server works out the price.
- A rental keeps the price of the day it was booked, even if the car gets more expensive later.
- It can be cancelled until the day before it starts. The days are free again, and the rental stays in the history.
- Customers must be 18 or older.

## No double bookings

Checking the dates and then saving is not enough: two people can check at the same moment, and both see a free car. So there are two locks on the door.

1. [`RentalService`](src/main/java/com/melselin/rentacar/services/RentalService.java) locks the car's row before it looks at the dates. The second person waits, looks again, and gets a clear answer: `409`, already taken.
2. The [table itself](src/main/resources/db/migration/V1__create_tables.sql) has an exclusion constraint, so PostgreSQL refuses overlapping dates no matter which code writes them.

[One test](src/test/java/com/melselin/rentacar/RentACarApiTest.java) sends twenty bookings for the same car at once and expects one `201` and nineteen `409`.

## Where things are

| Folder | What is in it |
| --- | --- |
| [`controllers`](src/main/java/com/melselin/rentacar/controllers) | the addresses of the API |
| [`services`](src/main/java/com/melselin/rentacar/services) | the rules |
| [`repositories`](src/main/java/com/melselin/rentacar/repositories) | the questions asked to the database |
| [`entities`](src/main/java/com/melselin/rentacar/entities) | the tables as Java classes |
| [`dtos`](src/main/java/com/melselin/rentacar/dtos) | what goes in and what comes out |
| [`core`](src/main/java/com/melselin/rentacar/core) | signing in, and one shape for every error |
| [`db/migration`](src/main/resources/db/migration) | the tables, created by Flyway |

## Tests

`./mvnw verify` runs them. They send real requests to the whole application, with a real PostgreSQL that Testcontainers starts in Docker. GitHub runs them on every push, then starts the Docker version and goes through `try-it.sh`.

## Where it comes from

The first version was my project at the Istanbul Kodluyor Java and React bootcamp, written between November 2023 and January 2024. This is the same idea, rebuilt in December 2026. Some of what was wrong with the first one:

| Then | Now |
| --- | --- |
| It stopped compiling when I added signing in | Built and tested on every push |
| A new car looked up its brand and its colour with its own number, so it got the wrong ones | The request names the brand and the colour |
| A car could not be changed without also changing its plate | Only the plates of other cars count |
| New addresses were checked, but never saved | An address belongs to a customer or an employee |
| Nothing compared the dates of two rentals | Checked by the code and by the database |
| Customers sent the length of the rental themselves | The server counts the days |
| A valid token got an empty answer, because the filter did not pass the request on | A valid token reaches the controller |
| The signing key was in the code | Every secret comes from the environment |
