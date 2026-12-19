# Gym Management System

A Java Swing desktop app for a gym. It has three roles: Admin, Trainer and Member.

Team: Mohamed Sherif, Rahma Ali, Omar Amgad, Amr Eissa

## How to run
You need Java 17 or newer. There are no extra libraries.

**IntelliJ:** open the project, mark `src` as Sources Root, then run `src/gym/Main.java`.

**Terminal (PowerShell), from the project folder:**
```
javac -d out (Get-ChildItem -Recurse src -Filter *.java | Resolve-Path -Relative)
java -cp out gym.Main
```

## Test accounts
They are created the first time the app runs.

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin123 |
| Trainer | trainer | trainer123 |
| Member | member | member123 |

The test member already has a one-month subscription, so you can try booking and check-in right away.

## Where the data is saved
Everything is saved in `data/gym.dat`. To start again with fresh data, close the app and delete this file.

## Folders
| Folder | What is inside |
|---|---|
| `src/gym/model` | the classes from the class diagram |
| `src/gym/service` | the rules (login, booking, payments and so on) |
| `src/gym/data` | `DataStore`: keeps all lists and saves them |
| `src/gym/ui` | the Swing windows and screens |
| `src/gym/util` | password hashing and input checks |
| `docs` | diagrams, mapping table and report |

The screens call the services, and the services use the DataStore. The screens never change the lists directly.
