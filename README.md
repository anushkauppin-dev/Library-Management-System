# Library-Management-System

A Smart Library Management System built in Java. It manages books, members and borrowing.
Different member types are built with **inheritance**, and borrowing and returning are
defined by **interfaces**.

## Features

- Book catalog that tracks how many copies are on the shelf
- Three member types, each with its own rules:

  | Member type      | Max books | Loan period | Late fee  |
  |------------------|-----------|-------------|-----------|
  | Student          | 3         | 14 days     | ₹10 / day |
  | Research Scholar | 5         | 30 days     | ₹5 / day  |
  | Faculty          | 10        | 30 days     | none      |

- Issue and return books, with due dates and fines calculated automatically
- Activity log of every issue and return
- Two ways to use it: a console menu and a web page

## OOP concepts used

| Concept                          | Where                                                        |
|----------------------------------|--------------------------------------------------------------|
| Interfaces with default methods  | `Borrowable`, `Returnable`                                   |
| Abstract class, abstract methods | `LibraryUser`                                                |
| Multi-level inheritance          | `LibraryUser` → `Student` → `ResearchScholar`                |
| Method overriding                | Each member type overrides the rules; `Faculty` overrides `borrowSlip()` |
| Dynamic method dispatch          | `LibraryUser member = new Faculty(...)`                      |
| `final` method                   | `LibraryUser.showMemberCard()`                               |
| Encapsulation                    | Private fields in `Book` and `Loan`                          |
| Custom exception                 | `LibraryException`                                           |

## Project structure

```
index.html                 Web page (talks to LibraryServer)
java/
  Book.java                A book and its copies
  Borrowable.java          Interface: borrowing
  Returnable.java          Interface: returning
  LibraryException.java    Error for broken library rules
  LibraryUser.java         Abstract base class for members
  Student.java             Member type
  ResearchScholar.java     Member type (extends Student)
  Faculty.java             Member type
  Loan.java                One borrowing record with due date
  Library.java             Manages books, members and loans
  LibraryApp.java          Console menu
  LibraryServer.java       Web server that connects index.html to the Java classes
```

## How to run

You need JDK 11 or newer.

```
cd java
javac *.java
```

Web version, then open http://localhost:8080:

```
java LibraryServer
```

Console version:

```
java LibraryApp
```

## Team

| Member   | Part                                                          |
|----------|---------------------------------------------------------------|
| Member 1 | Core model: `Book`, `Borrowable`, `Returnable`, `LibraryException` |
| Member 2 | Member types and library logic: `LibraryUser`, `Student`, `ResearchScholar`, `Faculty`, `Loan`, `Library` |
| Member 3 | Console app, web server and web page: `LibraryApp`, `LibraryServer`, `index.html` |
