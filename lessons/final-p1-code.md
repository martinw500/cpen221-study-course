# Programming questions: Part 1

Four workspace-style programming questions in the shape of PR1.4: a small class whose constructor validates and throws, and methods with edge cases. The first three each give you a stub class and a smoke test you can run yourself, and then grade you with a harder hidden suite. The fourth gives you a spec and asks you to write the tests. Read each javadoc carefully: every sentence in it is something the grading tests check.

On the quiz: 10 grading attempts, so debug with the smoke tests first and grade last.

## Isbn: validate and checksum

An ISBN-10 is the old 10-character book number, such as `0-306-40615-2`. Hyphens may be written anywhere, and the last character, the check digit, is computed from the first nine. The constructor must refuse bad input, so an `Isbn` that exists is always valid. The formula for the check digit, the hyphen grouping and the conversion to ISBN-13 are written in the javadoc, with a worked example each.

```exercise
title: Isbn: constructor, checkDigit, format, toIsbn13
file: src/main/java/practice/exam/Isbn.java
smoke: practice.exam.IsbnSmokeTest
grade: practice.exam.IsbnGradeTest
solution: solutions/exam/Isbn.java
```

## Slot: parse and compare times

A `Slot` is a booking such as `09:05-10:00`. The constructor parses and validates the text (exact format, hours 0 to 23, minutes 0 to 59, start before end). Then you write the length, the overlap test and the containment test, where the edges matter: a slot includes its start and excludes its end.

```exercise
title: Slot: parse, minutes, overlaps, contains, toString
file: src/main/java/practice/exam/Slot.java
smoke: practice.exam.SlotSmokeTest
grade: practice.exam.SlotGradeTest
solution: solutions/exam/Slot.java
```

## Gradebook: which exception, when

This class keeps scores for students. The specs say exactly which exception each method throws: `IllegalArgumentException` for bad arguments, a checked `UnknownStudentException` for a student that does not exist, and `IllegalStateException` when there is no one to answer about. The tests check the exception type each time, and that a failed call leaves the gradebook unchanged.

```exercise
title: Gradebook: addScore, average, remove, best, below
file: src/main/java/practice/exam/Gradebook.java
smoke: practice.exam.GradebookSmokeTest
grade: practice.exam.GradebookGradeTest
solution: solutions/exam/Gradebook.java
```

## Parking: write the tests

This time you do not write the implementation. The spec of `Parking.fee` is in `Parking.java`: a fee table with a free band, a first-hour band, an hourly rate that rounds up, a daily cap, and two inputs that must throw. Open `ParkingTest.java` and write JUnit tests from the spec alone. The grader runs them against a correct `Parking` and four broken ones, and each broken one must fail at least one of your tests. The file starts with one wrong example test: run the smoke tests, read why it fails, and fix it first.

The grading file holds the broken versions. Do not open it until you pass.

```exercise
title: Catch four broken car parks
file: src/test/java/practice/exam/ParkingTest.java
smoke: practice.exam.ParkingSmokeTest
grade: practice.exam.ParkingGradeTest
solution: solutions/exam/ParkingTest.java
```

## Recap

- A constructor that validates means every object that exists is valid, so the other methods can trust it.
- Read the spec for the exception type: bad argument, missing thing and bad state are three different exceptions.
- Edges decide most bugs: start included and end excluded, `<` against `<=`, "or part of" rounding up.
- A good test suite has one test next to every edge, plus the error cases, and it checks only what the spec promises.
