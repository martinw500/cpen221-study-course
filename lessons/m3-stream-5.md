# Grouping, counting and flatMap

```video
wu0ARvSE3Jk | Mastering the notorious groupingBy: Java Streams Tutorial Part 10 · Cave of Programming · 16 min
CwvlS3ViGFQ | Java 8 Streams | map () & flatMap() Example · Java Techie · 16 min
```

By the end of this lesson you can sort a list into groups with `groupingBy`, count or add up each group, pick the biggest group, and flatten lists inside elements with `flatMap`.

## Step 1: Put elements into groups

Reports often ask "per": posts per author, goals per team. `filter` cannot answer that: it only keeps or drops elements, and here every element stays and goes into some group. `Collectors.groupingBy` sorts the elements into a `Map` for you. You give it a function that says which group each element is in, called the **key**.

Every example in this lesson uses social media posts:

```java
record Post(String author, int likes, List<String> tags) { }
```

```java
List<Post> posts = List.of(
    new Post("Ana", 10, List.of("java", "fun")),
    new Post("Ben", 3,  List.of("java")),
    new Post("Ana", 7,  List.of("fun")),
    new Post("Cy",  1,  List.of()),
    new Post("Ben", 9,  List.of("streams")));

Map<String, List<Post>> byAuthor = posts.stream()
        .collect(Collectors.groupingBy(p -> p.author()));
```

`groupingBy` is used inside `collect(...)`, from the last lessons, and needs `import java.util.stream.Collectors;`. The map has one key per different author. Each value is the list of that author's posts, in their original order:

```text
Ana -> [the 10-like post, the 7-like post]
Ben -> [the 3-like post, the 9-like post]
Cy  -> [the 1-like post]
```

Do not rely on the order of the keys when you print a map. A map does not promise one.

```quiz
Using the `posts` list above, what is the value of `byAuthor.get("Ben").size()`?

= 2
hint: `byAuthor.get("Ben")` is the list of Ben's posts. How many posts does Ben have in `posts`?
hint: Ben wrote the post with 3 likes and the post with 9 likes.
> `get("Ben")` gives the list of all posts whose key is `"Ben"`: the 3-like and the 9-like post. Its size is 2. The map value is a list, so you can use any list method on it.
```

```code
title: Group words by length
hint: The key is the word's length. The elements being grouped are the words themselves.
hint: `collect(Collectors.groupingBy(w -> w.length()))`.
hint: `return words.stream().collect(Collectors.groupingBy(w -> w.length()));`
Write `static Map<Integer, List<String>> byLength(List<String> words)`. It groups the words by their length. Words in the same group stay in their original order.

For example, `byLength(List.of("a", "bb", "c"))` is `{1=[a, c], 2=[bb]}`.

~~~starter
import java.util.*;
import java.util.stream.*;

static Map<Integer, List<String>> byLength(List<String> words) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
Check.check("byLength([a, bb, c])", Map.of(1, List.of("a", "c"), 2, List.of("bb")), () -> byLength(List.of("a", "bb", "c")));
Check.check("byLength([])", Map.of(), () -> byLength(List.of()));
Check.check("byLength([tea, ox, cup, ant])", Map.of(2, List.of("ox"), 3, List.of("tea", "cup", "ant")), () -> byLength(List.of("tea", "ox", "cup", "ant")));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

static Map<Integer, List<String>> byLength(List<String> words) {
    return words.stream().collect(Collectors.groupingBy(w -> w.length()));
}
~~~
```

## Step 2: Count or add up each group

Often you do not want the list in each group. You want one number about it, like how many. `groupingBy` takes a **second argument** that says what to do with each group's elements. These are the common ones:

| Second argument | Each value is | Type |
| --- | --- | --- |
| `Collectors.counting()` | how many elements | `Long` |
| `Collectors.summingInt(f)` | the sum of `f(element)` | `Integer` |
| `Collectors.averagingInt(f)` | the average of `f(element)` | `Double` |
| `Collectors.maxBy(comparator)` | the biggest element, maybe none | `Optional<T>` |

```java
Map<String, Long> postCount = posts.stream()
        .collect(Collectors.groupingBy(p -> p.author(), Collectors.counting()));
// Ana=2, Ben=2, Cy=1

Map<String, Integer> likes = posts.stream()
        .collect(Collectors.groupingBy(p -> p.author(), Collectors.summingInt(p -> p.likes())));
// Ana=17, Ben=12, Cy=1
```

Watch the types. `counting()` gives a `Long` (a whole number that can be bigger than an `int`), not an `Integer`. The map must be declared `Map<String, Long>`. `Map<String, Integer>` does not compile.

```quiz
Using `posts` from Step 1, what is the value for `"Ana"` in this map? Type the number.

~~~java
Map<String, Double> avg = posts.stream()
        .collect(Collectors.groupingBy(p -> p.author(),
                 Collectors.averagingInt(p -> p.likes())));
~~~

= 8.5
hint: Which posts does Ana have, and how many likes does each have?
hint: Ana has posts with 10 and 7 likes. Their average is (10 + 7) / 2.
> Ana's posts have 10 and 7 likes, so the average is 17 / 2 = 8.5. The value is a `Double`, which is why it prints with a decimal point.
```

```code
title: Posts per author
hint: This is `groupingBy` with a second argument that counts.
hint: `Collectors.counting()` is the second argument. The key is `p.author()`.
hint: `return posts.stream().collect(Collectors.groupingBy(p -> p.author(), Collectors.counting()));`
Write `static Map<String, Long> postsPerAuthor(List<Post> posts)`. It returns, for each author, how many posts they wrote.

~~~starter
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static Map<String, Long> postsPerAuthor(List<Post> posts) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
List<Post> posts = List.of(new Post("Ana", 10, List.of("java", "fun")), new Post("Ben", 3, List.of("java")), new Post("Ana", 7, List.of("fun")), new Post("Cy", 1, List.of()), new Post("Ben", 9, List.of("streams")));
Check.check("postsPerAuthor(posts)", Map.of("Ana", 2L, "Ben", 2L, "Cy", 1L), () -> postsPerAuthor(posts));
Check.check("postsPerAuthor([])", Map.of(), () -> postsPerAuthor(List.of()));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static Map<String, Long> postsPerAuthor(List<Post> posts) {
    return posts.stream().collect(Collectors.groupingBy(p -> p.author(), Collectors.counting()));
}
~~~
```

```code
title: Likes per author
hint: The key is still the author. What goes in the second argument now, to add up the likes in each group?
hint: `Collectors.summingInt(p -> p.likes())`.
hint: `return posts.stream().collect(Collectors.groupingBy(p -> p.author(), Collectors.summingInt(p -> p.likes())));`
Write `static Map<String, Integer> likesPerAuthor(List<Post> posts)`. It returns, for each author, the total likes of all their posts.

~~~starter
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static Map<String, Integer> likesPerAuthor(List<Post> posts) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
List<Post> posts = List.of(new Post("Ana", 10, List.of("java", "fun")), new Post("Ben", 3, List.of("java")), new Post("Ana", 7, List.of("fun")), new Post("Cy", 1, List.of()), new Post("Ben", 9, List.of("streams")));
Check.check("likesPerAuthor(posts)", Map.of("Ana", 17, "Ben", 12, "Cy", 1), () -> likesPerAuthor(posts));
Check.check("likesPerAuthor([])", Map.of(), () -> likesPerAuthor(List.of()));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static Map<String, Integer> likesPerAuthor(List<Post> posts) {
    return posts.stream().collect(Collectors.groupingBy(p -> p.author(), Collectors.summingInt(p -> p.likes())));
}
~~~
```

## Step 3: Find the biggest group

Now a common report: who wrote the most posts? You have a `Map<String, Long>` of counts. A `Map` itself has no `stream()`. But you can stream its **entries**. An **entry** is one key-value pair of the map, of type `Map.Entry<K, V>`, with `getKey()` and `getValue()`.

```java
posts.stream()
     .collect(Collectors.groupingBy(p -> p.author(), Collectors.counting()))   // Map<String, Long>
     .entrySet().stream()                                                      // Stream<Map.Entry<String, Long>>
     .max(Map.Entry.comparingByValue())                                        // the entry with the biggest count
```

- `entrySet()` is the set of all the map's entries, and `.stream()` makes a stream of them.
- `Map.Entry.comparingByValue()` is a ready-made `Comparator` that compares two entries by their values.
- `max(...)` returns an `Optional<Map.Entry<String, Long>>`, empty if the map is empty.

To get just the author out of the `Optional`, use `map`, from the Optional lesson: `.map(e -> e.getKey())`.

```quiz
`e` has type `Map.Entry<String, Long>` and holds the pair `"Ana" -> 2`. Which expression gives the `2`?

- [ ] `e.getKey()` :: That is the key, `"Ana"`.
- [x] `e.getValue()`
- [ ] `e.get("Ana")` :: `get(key)` is a method of the `Map`. An entry is one pair, and it has `getKey()` and `getValue()`.
- [ ] `e.size()` :: An entry is a single pair. It has no size.

> `getKey()` returns the left side of the pair and `getValue()` returns the right side. When you stream a map's entries, the `Comparator` of `comparingByValue()` uses `getValue()` for you.
```

```code
title: The most active author
hint: Group by author and count, as in Step 2. Then stream the map's entries.
hint: After the grouping: `.entrySet().stream().max(Map.Entry.comparingByValue())`, then `.map(e -> e.getKey())`.
hint: `return posts.stream().collect(Collectors.groupingBy(p -> p.author(), Collectors.counting())).entrySet().stream().max(Map.Entry.comparingByValue()).map(e -> e.getKey());`
Write `static Optional<String> mostActive(List<Post> posts)`. It returns the author who wrote the most posts, or an empty `Optional` if `posts` is empty. You can assume only one author has the most posts.

~~~starter
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static Optional<String> mostActive(List<Post> posts) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
List<Post> posts = List.of(new Post("Ana", 10, List.of("java")), new Post("Ben", 3, List.of()), new Post("Ana", 7, List.of()), new Post("Cy", 1, List.of()), new Post("Ana", 9, List.of()));
Check.check("mostActive(posts)", Optional.of("Ana"), () -> mostActive(posts));
Check.check("mostActive(one post by Cy)", Optional.of("Cy"), () -> mostActive(List.of(new Post("Cy", 1, List.of()))));
Check.check("mostActive([])", Optional.empty(), () -> mostActive(List.of()));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static Optional<String> mostActive(List<Post> posts) {
    return posts.stream()
                .collect(Collectors.groupingBy(p -> p.author(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey());
}
~~~
```

## Step 4: flatMap for lists inside elements

Each `Post` has a list of tags. Suppose you want every tag used anywhere. `map` will not do it, because `map` turns each post into one new element, and here that element is a **list**:

```java
posts.stream().map(p -> p.tags())      // Stream<List<String>>: a stream of lists
```

`flatMap` fixes this. Its lambda turns each element into a **stream**, and `flatMap` joins all those streams into one:

```java
posts.stream().flatMap(p -> p.tags().stream())      // Stream<String>: one stream of tags
```

For the `posts` above this stream holds `java, fun, java, fun, streams` in order (Cy's post has no tags and adds nothing). Then you can use any stream step on the tags: `distinct()`, `filter`, `count()`.

```quiz
`a.tags()` is `[x]`, `b.tags()` is `[y, z]`, and `c.tags()` is `[x]`. What does this return? Write the elements with commas and no spaces.

~~~java
List.of(a, b, c).stream()
    .flatMap(p -> p.tags().stream())
    .distinct()
    .toList()
~~~

= x,y,z
hint: First write down the stream `flatMap` makes: all the tags, in the order the posts come.
hint: `flatMap` gives x, y, z, x. `distinct` keeps the first copy of each.
> `flatMap` joins the tag streams into `x, y, z, x`. `distinct` drops the second `x`, leaving `x, y, z`. With `map` instead of `flatMap` you would have had a stream of lists, and `distinct` would compare lists.
```

```code
title: Every tag, once
hint: You want one stream of strings, not a stream of lists. Which operation flattens?
hint: `flatMap(p -> p.tags().stream())` gives the tags. Then drop the repeats with `distinct()`.
hint: `return posts.stream().flatMap(p -> p.tags().stream()).distinct().toList();`
Write `static List<String> allTags(List<Post> posts)`. It returns every tag used in any post, each one once, in the order they first appear.

For the `posts` above it returns `[java, fun, streams]`.

~~~starter
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static List<String> allTags(List<Post> posts) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<Post> posts = List.of(new Post("Ana", 10, List.of("java", "fun")), new Post("Ben", 3, List.of("java")), new Post("Ana", 7, List.of("fun")), new Post("Cy", 1, List.of()), new Post("Ben", 9, List.of("streams")));
Check.check("allTags(posts)", List.of("java", "fun", "streams"), () -> allTags(posts));
Check.check("allTags([])", List.of(), () -> allTags(List.of()));
Check.check("allTags(posts with no tags)", List.of(), () -> allTags(List.of(new Post("Cy", 1, List.of()))));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static List<String> allTags(List<Post> posts) {
    return posts.stream().flatMap(p -> p.tags().stream()).distinct().toList();
}
~~~
```

## Step 5: Put it together

Two reports, each using a tool from this lesson. The first needs `groupingBy`, a sum and the biggest entry. The second needs `filter`, `flatMap`, `distinct` and `sorted`. The first uses a new record:

```java
record Player(String name, String team, int goals) { }
```

```code
title: The team with the most goals
hint: Group the players by team, adding up goals in each group.
hint: `groupingBy(p -> p.team(), Collectors.summingInt(p -> p.goals()))`, then `.entrySet().stream().max(Map.Entry.comparingByValue())`.
hint: Finish with `.map(e -> e.getKey())` to turn the entry into the team name.
Write `static Optional<String> topTeam(List<Player> players)`. It returns the team whose players scored the most goals **in total**, or an empty `Optional` if there are no players. You can assume only one team has the highest total.

~~~starter
import java.util.*;
import java.util.stream.*;

record Player(String name, String team, int goals) { }

static Optional<String> topTeam(List<Player> players) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
List<Player> ps = List.of(new Player("Ana", "Reds", 3), new Player("Ben", "Blues", 5), new Player("Caz", "Reds", 1), new Player("Dev", "Greens", 0), new Player("Eli", "Blues", 4));
Check.check("topTeam(ps)", Optional.of("Blues"), () -> topTeam(ps));
Check.check("topTeam(one team)", Optional.of("Reds"), () -> topTeam(List.of(new Player("Ana", "Reds", 0))));
Check.check("topTeam([])", Optional.empty(), () -> topTeam(List.of()));
Check.check("topTeam(many small scores beat one big one)", Optional.of("Reds"), () -> topTeam(List.of(new Player("A", "Reds", 2), new Player("B", "Reds", 2), new Player("C", "Reds", 2), new Player("D", "Blues", 5))));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Player(String name, String team, int goals) { }

static Optional<String> topTeam(List<Player> players) {
    return players.stream()
                  .collect(Collectors.groupingBy(p -> p.team(), Collectors.summingInt(p -> p.goals())))
                  .entrySet().stream()
                  .max(Map.Entry.comparingByValue())
                  .map(e -> e.getKey());
}
~~~
```

```code
title: Tags of popular posts
hint: Order of stages: first keep the popular posts, then flatten their tags, then drop repeats, then sort.
hint: `filter(p -> p.likes() >= minLikes)`, then `flatMap(p -> p.tags().stream())`, then `distinct()`, `sorted()`.
hint: `return posts.stream().filter(p -> p.likes() >= minLikes).flatMap(p -> p.tags().stream()).distinct().sorted().toList();`
Write `static List<String> popularTags(List<Post> posts, int minLikes)`. It returns every tag that appears in a post with at least `minLikes` likes, each tag once, in alphabetical order.

~~~starter
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static List<String> popularTags(List<Post> posts, int minLikes) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<Post> posts = List.of(new Post("Ana", 10, List.of("java", "fun")), new Post("Ben", 3, List.of("java", "zzz")), new Post("Ana", 7, List.of("fun", "art")), new Post("Cy", 1, List.of()), new Post("Ben", 9, List.of("streams")));
Check.check("popularTags(posts, 7)", List.of("art", "fun", "java", "streams"), () -> popularTags(posts, 7));
Check.check("popularTags(posts, 10)", List.of("fun", "java"), () -> popularTags(posts, 10));
Check.check("popularTags(posts, 100)", List.of(), () -> popularTags(posts, 100));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Post(String author, int likes, List<String> tags) { }

static List<String> popularTags(List<Post> posts, int minLikes) {
    return posts.stream()
                .filter(p -> p.likes() >= minLikes)
                .flatMap(p -> p.tags().stream())
                .distinct()
                .sorted()
                .toList();
}
~~~
```

## Recap

- `collect(Collectors.groupingBy(f))` sorts elements into a `Map<Key, List<Element>>`, where `f` gives each element's key. Do not rely on the order of the keys.
- A second argument says what to do with each group: `counting()` (a `Long`), `summingInt(f)`, `averagingInt(f)` (a `Double`), `maxBy(comparator)` (an `Optional`).
- To find the biggest group, stream the map's entries: `.entrySet().stream().max(Map.Entry.comparingByValue())`. The result is an `Optional` of an entry, and `getKey()` and `getValue()` open it.
- Use `flatMap` when each element holds a list. Its lambda returns a stream for each element, and `flatMap` joins those streams into one. `map` would leave you with a stream of lists.
