# Quiz 4 review

Quiz 4 is a coding quiz in a VS Code workspace, graded by hidden tests. On the stream question you may not use loops or local variables, and a method that breaks that rule scores 0 even if it passes. A compiler error inside a lambda fails every method's tests, so fix every red squiggle before you finish.

Your mark for this part is the better of the quiz and the matching section on the final, so a bad day is recoverable. Still, these are the points you can get in one evening.

## Checklist

- Build pipelines as source, intermediate, terminal. Nothing runs without the terminal.
- `filter` then `limit` is not `limit` then `filter`.
- After `map`, the lambda parameter is the new type.
- `reduce(identity, f)` returns `T`. `reduce(f)` returns `Optional<T>`.
- `>=` in a "pick a winner" reduce: the later element wins ties.
- `mapToInt(...).sum()` is 0 on empty. `average()` is `OptionalDouble`.
- `flatMap(x -> x.getList().stream())` flattens.
- `start` makes a thread; `run` is a normal call; `join` waits and makes results visible.
- Fork-join: `[lo, hi)`, `i < hi`, `mid = (lo + hi) / 2`, `left.start(); right.run(); left.join();`.
- Count starts by drawing the tree. The root is run, not started.

## Mixed practice

These use this list, in order:

```java
List<Book> books = List.of(
    new Book("Dune", "SF", 412, 5),
    new Book("Emma", "Classic", 500, 4),
    new Book("Neuromancer", "SF", 271, 5),
    new Book("It", "Horror", 1138, 3),
    new Book("Dracula", "Horror", 418, 5),
    new Book("Kindred", "SF", 264, 2));
// Book(title, genre, pages, rating)
```

```quiz
~~~java
books.stream()
    .filter(b -> b.getGenre().equals("SF"))
    .map(Book::getTitle)
    .limit(2)
    .toList()
~~~
= Dune,Neuromancer
> The SF books are Dune, Neuromancer, Kindred. Keep the first two.
```

```quiz
~~~java
books.stream()
    .limit(2)
    .filter(b -> b.getGenre().equals("SF"))
    .map(Book::getTitle)
    .toList()
~~~
= Dune
> The first two books are Dune and Emma. Only Dune is SF.
```

```quiz
~~~java
books.stream()
    .map(Book::getPages)
    .filter(p -> p > 400)
    .reduce(0, (a, b) -> a + b)
~~~
= 2468
> 412 + 500 + 1138 + 418. Neuromancer (271) and Kindred (264) are dropped.
```

```quiz
~~~java
books.stream()
    .filter(b -> b.getRating() >= 5)
    .map(Book::getGenre)
    .distinct()
    .toList()
~~~
= SF,Horror
> Rated 5: Dune (SF), Neuromancer (SF), Dracula (Horror). `distinct` keeps first appearances.
```

For a question whose answer is an `Optional`: type the value inside it, or `empty` if there is none.

```quiz
~~~java
books.stream()
    .filter(b -> !b.getGenre().equals("Horror"))
    .reduce((a, b) -> b.getRating() >= a.getRating() ? b : a)
    .map(Book::getTitle)
~~~
= Neuromancer
> Horror is gone, so Dracula is out. Dune and Neuromancer tie at 5, and `>=` makes the later one win.
```

```quiz
~~~java
books.stream()
    .filter(b -> b.getPages() > 2000)
    .map(Book::getTitle)
    .findFirst()
~~~
= empty
> No book has more than 2000 pages, so `findFirst` has nothing to return.
```

```quiz
Which of these compile? Select every one.
- [ ] `int r = books.stream().map(Book::getPages).reduce((a, b) -> a + b);`
- [x] `Optional<Book> r = books.stream().reduce((a, b) -> a.getPages() > b.getPages() ? a : b);`
- [x] `int r = books.stream().mapToInt(Book::getPages).sum();`
- [ ] `List<String> r = books.stream().map(Book::getTitle).filter(b -> b.getPages() > 100).toList();`
> The first returns `Optional<Integer>`, not `int`. The last calls `getPages` on a `String`.
```

```quiz
`P` then `Q` is one thread `p`; `R` is thread `r`. Main runs `p.start(); r.run(); System.out.print("."); p.join();`. Which outputs are possible? Select every one.
- [x] `PQR.`
- [x] `R.PQ`
- [x] `RP.Q`
- [ ] `PQ.R`
- [ ] `QPR.`
> R runs on main, so R is always before the dot. P and Q can land anywhere relative to R and the dot, because the join is after the dot. Q before P is never possible: they are in one thread.
```

```quiz
Length 6000, `CUTOFF = 1000`, split in half, and the split does `left.start(); right.start();` then joins both. The client calls `run()` on the root. How many times is `start()` called?
= 14
> Sizes 6000, 3000, 1500, then 750 (a leaf). Splits: 1 + 2 + 4 = 7. Two starts per split: 14. The root is run, not started.
```

## Then

1. Make sure every exercise in Modules 3 and 4 shows green on the full grading tests, and work through the **Module 3 practice** and **Module 4 practice** pages.
2. Then do the official PR4 on PrairieLearn: unlimited attempts, and it is the real format. Do it in the browser, without AI, the same way you will take the quiz.
3. Anything you missed twice, tell Claude in VS Code. It will add it to `course/PROGRESS.md` and retest you tomorrow morning.
