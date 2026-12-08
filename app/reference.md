## Map&lt;K, V&gt;
`HashMap` (no order), `TreeMap` (sorted keys), `LinkedHashMap` (insertion order). [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Map.html)

- `Map<String, Integer> m = new HashMap<>();` make an empty map
- `Map.of("a", 1, "b", 2)` fixed map you can't change (no `null`s)
- `m.put(k, v)` add or replace; returns the old value, or `null` if there was none
- `m.get(k)` the value for `k`, or `null` if `k` is missing
- `m.getOrDefault(k, d)` the value for `k`, or `d` if missing
- `m.containsKey(k)` / `m.containsValue(v)` is it in there? (`containsValue` scans everything)
- `m.remove(k)` delete `k`; returns its old value or `null`
- `m.putIfAbsent(k, v)` put only if `k` is missing
- `m.size()` / `m.isEmpty()` / `m.clear()` count, empty?, remove all
- `m.keySet()` a `Set<K>` of the keys (a live view: removing from it removes from the map)
- `m.values()` a `Collection<V>` of the values (may repeat)
- `m.entrySet()` a `Set<Map.Entry<K,V>>`; each entry has `e.getKey()`, `e.getValue()`, `e.setValue(v)`
- `m.merge(k, 1, Integer::sum)` counting: put 1 if missing, else add 1
- `m.computeIfAbsent(k, x -> new ArrayList<>()).add(v)` grouping: make the list the first time, then add
- `m.forEach((k, v) -> ...)` run code on each pair
- `Map.copyOf(m)` unmodifiable copy
- Loop: `for (Map.Entry<String, Integer> e : m.entrySet()) { e.getKey(); e.getValue(); }`
- TreeMap only: `firstKey()`, `lastKey()`, `floorKey(k)` (largest ≤ k), `ceilingKey(k)` (smallest ≥ k), `headMap(k)`, `tailMap(k)`

## List&lt;E&gt;
`ArrayList` (fast get by index), `LinkedList`. [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/List.html)

- `List<String> xs = new ArrayList<>();` make an empty list
- `List.of(1, 2, 3)` fixed list you can't change; `new ArrayList<>(List.of(1, 2, 3))` for one you can
- `xs.add(x)` add at the end; `xs.add(i, x)` insert at index `i`
- `xs.get(i)` element at `i` (throws `IndexOutOfBoundsException` if out of range)
- `xs.set(i, x)` replace at `i`; returns the old element
- `xs.remove(i)` remove at index `i` (an `int`); `xs.remove(x)` remove the first equal object. On a `List<Integer>`, `remove(Integer.valueOf(5))` removes the value 5
- `xs.size()` / `xs.isEmpty()` / `xs.clear()`
- `xs.contains(x)` / `xs.indexOf(x)` / `xs.lastIndexOf(x)` uses `equals`; `indexOf` gives -1 if missing
- `xs.addAll(other)` add every element of another collection
- `xs.subList(from, to)` view of `[from, to)`: changes go through to `xs`
- `xs.sort(Comparator.naturalOrder())` / `xs.sort(null)` sort in place
- `xs.removeIf(x -> x < 0)` remove every match
- `xs.replaceAll(x -> x * 2)` change every element
- `xs.reversed()` reversed view (Java 21+)
- `xs.getFirst()` / `xs.getLast()` (Java 21+)
- `List.copyOf(xs)` unmodifiable copy (defensive copying)
- `xs.toArray(new String[0])` to an array
- Changing a list while a for-each loop walks it throws `ConcurrentModificationException`: use `removeIf` or an `Iterator`

## Set&lt;E&gt;
No duplicates. `HashSet` (no order), `TreeSet` (sorted), `LinkedHashSet` (insertion order). [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Set.html)

- `Set<String> s = new HashSet<>();` / `Set.of("a", "b")`
- `s.add(x)` returns `true` if it was new, `false` if already there
- `s.remove(x)` / `s.contains(x)` / `s.size()` / `s.isEmpty()`
- `s.addAll(t)` union (changes `s`)
- `s.retainAll(t)` intersection (changes `s`)
- `s.removeAll(t)` difference (changes `s`)
- `s.containsAll(t)` is `t` a subset of `s`?
- HashSet and HashMap need `equals` **and** `hashCode` overridden on your own classes, or equal objects count as different
- TreeSet only: `first()`, `last()`, `floor(x)`, `ceiling(x)`, `headSet(x)`, `tailSet(x)`, `pollFirst()`

## Queue, Stack, PriorityQueue
[Deque Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Deque.html)

- `Deque<Integer> d = new ArrayDeque<>();` use it as a stack or a queue (prefer it over `Stack`)
- Stack: `d.push(x)`, `d.pop()` (throws if empty), `d.peek()` (`null` if empty)
- Queue: `d.offer(x)` / `d.add(x)` add at the back, `d.poll()` take from the front (`null` if empty), `d.peek()` look at the front
- Both ends: `addFirst`, `addLast`, `pollFirst`, `pollLast`, `peekFirst`, `peekLast`
- `PriorityQueue<Integer> pq = new PriorityQueue<>();` `poll()` always gives the smallest
- `new PriorityQueue<>(Comparator.reverseOrder())` gives the largest first

## String
Strings never change: every method returns a new string. [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/String.html)

- `s.length()` number of chars (a method, unlike arrays' `.length`)
- `s.charAt(i)` the `char` at index `i`
- `s.substring(a)` from `a` to the end; `s.substring(a, b)` chars `[a, b)`
- `s.indexOf("x")` / `s.indexOf('x')` first position, or -1; `s.lastIndexOf(...)`
- `s.contains("x")` / `s.startsWith("x")` / `s.endsWith("x")`
- `s.equals(t)` same characters (never use `==` for this); `s.equalsIgnoreCase(t)`
- `s.compareTo(t)` negative, 0 or positive, dictionary order
- `s.isEmpty()` length 0; `s.isBlank()` only spaces
- `s.toUpperCase()` / `s.toLowerCase()` / `s.trim()` / `s.strip()`
- `s.split(",")` to a `String[]` (the argument is a regex: `split("\\s+")` splits on any whitespace, `split("\\.")` on a dot)
- `s.replace("a", "b")` every occurrence; `s.replaceAll(regex, x)` with a regex
- `s.toCharArray()` to a `char[]`; `s.chars()` an `IntStream` of the chars
- `s.repeat(3)` / `String.join(", ", list)` / `String.valueOf(x)` any value to a string
- `String.format("%d items, %.2f each, %s", n, price, name)` / `s.formatted(...)`
- `"" + x` also turns anything into a string

## StringBuilder
A string you can change; use it to build a string in a loop. [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/StringBuilder.html)

- `StringBuilder sb = new StringBuilder();`
- `sb.append(x)` add anything at the end; returns `sb`, so calls chain: `sb.append(a).append(", ")`
- `sb.insert(i, x)` / `sb.deleteCharAt(i)` / `sb.setCharAt(i, c)` / `sb.reverse()`
- `sb.length()` / `sb.charAt(i)` / `sb.setLength(0)` clear it
- `sb.toString()` the finished `String`

## char and Character
- `char c = 'a';` single quotes; a `char` is a number underneath: `'a' + 1 == 98`, `(char) ('a' + 1) == 'b'`
- `c - '0'` digit char to its `int` (`'7' - '0' == 7`)
- `Character.isDigit(c)` / `isLetter(c)` / `isLetterOrDigit(c)` / `isWhitespace(c)` / `isUpperCase(c)`
- `Character.toUpperCase(c)` / `Character.toLowerCase(c)`
- `Character.getNumericValue(c)`

## Numbers and casting
- `Integer.parseInt("42")` string to `int` (throws `NumberFormatException` on bad input); `Double.parseDouble("1.5")`
- `Integer.valueOf(5)` boxed `Integer`; Java boxes and unboxes for you (`List<Integer>` holds `Integer`)
- Compare boxed `Integer`s with `.equals`, not `==` (`==` only works for small values by luck)
- `Integer.MAX_VALUE` / `Integer.MIN_VALUE` (2³¹−1 and −2³¹); going past wraps around silently
- `Integer.compare(a, b)` safe compare (don't use `a - b`, it can overflow)
- `Integer.toString(n)` / `Integer.toBinaryString(n)` / `Integer.sum(a, b)` / `Integer.max(a, b)`
- `7 / 2 == 3` (int division drops the fraction); `7 / 2.0 == 3.5`
- `7 % 3 == 1`, `-7 % 3 == -1`; `Math.floorMod(-7, 3) == 2`
- `(int) 3.9 == 3` casting cuts off the decimals; `(double) n` to divide as decimals
- `long` holds bigger whole numbers (`10_000_000_000L`)

## Math
[Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Math.html)

- `Math.max(a, b)` / `Math.min(a, b)` / `Math.abs(x)`
- `Math.pow(a, b)` (a `double`) / `Math.sqrt(x)`
- `Math.round(x)` nearest (returns `long` for a `double`) / `Math.floor(x)` / `Math.ceil(x)` (both `double`)
- `Math.floorMod(a, b)` remainder that is never negative for positive `b`
- `Math.addExact(a, b)` / `multiplyExact` throw `ArithmeticException` instead of overflowing
- `Math.random()` a `double` in `[0, 1)`
- `Math.PI`, `Math.sin`, `Math.cos`

## Arrays
Built-in arrays and the `Arrays` helper class. [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Arrays.html)

- `int[] a = new int[5];` five zeros; `int[] a = {3, 1, 2};`
- `a.length` the size (a field, no parentheses); fixed once made
- `int[][] grid = new int[rows][cols];` `grid[r][c]`, `grid.length` rows, `grid[0].length` cols
- `Arrays.toString(a)` `"[3, 1, 2]"` (printing `a` directly shows junk like `[I@1b6d3586`)
- `Arrays.sort(a)` sort in place; `Arrays.sort(a, from, to)`
- `Arrays.equals(a, b)` same contents (`a.equals(b)` only checks it's the same array)
- `Arrays.copyOf(a, n)` / `Arrays.copyOfRange(a, from, to)` / `a.clone()`
- `Arrays.fill(a, 7)` / `Arrays.asList(1, 2, 3)` / `Arrays.stream(a)`
- `Arrays.binarySearch(a, x)` index of `x` in a sorted array

## Collections class
[Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Collections.html)

- `Collections.sort(list)` / `Collections.sort(list, comparator)`
- `Collections.reverse(list)` / `Collections.shuffle(list)` / `Collections.swap(list, i, j)`
- `Collections.max(c)` / `Collections.min(c)` (optionally with a comparator)
- `Collections.unmodifiableList(xs)` read-only **view**: still changes if `xs` changes (`List.copyOf` doesn't)
- `Collections.unmodifiableMap(m)` / `unmodifiableSet(s)`
- `Collections.emptyList()` / `Collections.frequency(c, x)` / `Collections.nCopies(n, x)`
- `Collections.synchronizedList(xs)` thread-safe wrapper

## Loops and iterators
- `for (int i = 0; i < xs.size(); i++)` by index
- `for (String x : xs)` for-each over any array or `Iterable`
- `Iterator<String> it = xs.iterator(); while (it.hasNext()) { String x = it.next(); if (...) it.remove(); }` the safe way to remove while looping
- Make your class work with for-each: `implements Iterable<T>` and write `public Iterator<T> iterator()`
- `break` leaves the loop; `continue` skips to the next pass

## equals, hashCode, toString
Every class gets these from `Object`; override them for value-like classes.

- Default `equals` is `==` (same object). Override it to compare contents
- Rule: if `a.equals(b)` then `a.hashCode() == b.hashCode()`. Override both or neither
- Template: `@Override public boolean equals(Object o) { if (!(o instanceof Point p)) return false; return x == p.x && y == p.y; }`
- `@Override public int hashCode() { return Objects.hash(x, y); }`
- `@Override public String toString() { return "(" + x + ", " + y + ")"; }`
- `Objects.equals(a, b)` null-safe equals; `Objects.requireNonNull(x)` throws `NullPointerException` early
- `==` on objects asks "same object?"; on primitives (`int`, `char`, `double`) it compares values

## Comparable and Comparator
- `class Card implements Comparable<Card> { public int compareTo(Card o) { return Integer.compare(rank, o.rank); } }` the natural order
- `compareTo` returns negative (this first), 0 (tie), positive (other first)
- `Comparator<String> byLen = Comparator.comparingInt(String::length);`
- `.reversed()` / `.thenComparing(String::compareTo)` / `.thenComparingInt(...)`
- `Comparator.comparing(Person::name)` / `Comparator.naturalOrder()` / `Comparator.reverseOrder()`
- `(a, b) -> a.age() - b.age()` works but can overflow; prefer `Integer.compare` or `comparingInt`

## Optional
A box that has one value or none, instead of returning `null`. [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Optional.html)

- `Optional.of(x)` / `Optional.empty()` / `Optional.ofNullable(x)`
- `o.isPresent()` / `o.isEmpty()` / `o.get()` (throws if empty)
- `o.orElse(d)` value or `d`; `o.orElseThrow()`
- `o.map(f)` / `o.filter(p)` / `o.ifPresent(x -> ...)`

## Lambdas and functional interfaces
- `x -> x * 2` / `(a, b) -> a + b` / `() -> 42` / `x -> { stmts; return y; }`
- Method references: `String::length` (`s -> s.length()`), `Integer::sum`, `System.out::println`, `ArrayList::new`
- `Function<A, B>` `apply(a)`; `.andThen(g)` / `.compose(g)`
- `BiFunction<A, B, C>` `apply(a, b)`
- `Predicate<T>` `test(t)` returns boolean; `.and(p)` / `.or(p)` / `.negate()`
- `Supplier<T>` `get()`; `Consumer<T>` `accept(t)`
- `UnaryOperator<T>` (T to T), `BinaryOperator<T>` (T, T to T)
- Any interface with exactly one abstract method can be written as a lambda
- Local variables a lambda uses must be effectively final (never reassigned)

## Streams
Build a pipeline: source, then zero or more middle steps, then one end step. Nothing runs until the end step. [Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Stream.html)

- Sources: `xs.stream()`, `Stream.of(a, b)`, `Arrays.stream(arr)`, `IntStream.range(0, n)` (0..n-1), `IntStream.rangeClosed(1, n)`, `s.chars()`
- `.filter(x -> x > 0)` keep matches
- `.map(x -> x * 2)` change each; `.mapToInt(String::length)` to an `IntStream`; `.boxed()` back to `Stream<Integer>`
- `.flatMap(x -> x.children().stream())` each element to many, flattened
- `.sorted()` / `.sorted(comparator)` / `.distinct()` / `.limit(n)` / `.skip(n)` / `.peek(f)`
- End: `.toList()` (unmodifiable) / `.collect(Collectors.toList())`
- End: `.count()` / `.forEach(f)` / `.anyMatch(p)` / `.allMatch(p)` / `.noneMatch(p)`
- End: `.findFirst()` / `.min(cmp)` / `.max(cmp)` give an `Optional`
- End: `.reduce(0, Integer::sum)` fold everything into one value
- IntStream end: `.sum()` / `.average()` (`OptionalDouble`) / `.max()` / `.toArray()`
- `Collectors.groupingBy(String::length)` `Map<Integer, List<String>>`
- `Collectors.groupingBy(f, Collectors.counting())` `Map<K, Long>` counts
- `Collectors.groupingBy(f, Collectors.summingInt(g))` / `averagingInt(g)` / `mapping(g, toList())`
- `Collectors.toMap(keyFn, valueFn)` (throws on duplicate keys; add `(a, b) -> a + b` to merge)
- `Collectors.joining(", ")` strings to one string; `Collectors.toSet()` / `partitioningBy(p)`
- `.parallel()` runs on several threads; only safe when the steps don't share mutable state

## Exceptions
- `throw new IllegalArgumentException("n must be positive");`
- `try { ... } catch (IOException e) { ... } finally { always runs }`
- `catch (A | B e)` catch either type
- try-with-resources closes for you: `try (var in = new BufferedReader(new FileReader(f))) { ... }`
- Checked (must catch or declare `throws`): `IOException`, `InterruptedException`, `Exception`
- Unchecked (`RuntimeException`): `IllegalArgumentException`, `IllegalStateException`, `NullPointerException`, `IndexOutOfBoundsException`, `ArithmeticException`, `UnsupportedOperationException`, `ConcurrentModificationException`, `NoSuchElementException`, `ClassCastException`, `NumberFormatException`
- Your own: `class BadInputException extends Exception { BadInputException(String msg) { super(msg); } }`
- `e.getMessage()` / `e.printStackTrace()`

## Classes and records
- `final` field: assigned once; `static`: one shared copy for the class
- `private` (this class only), no keyword (same package), `protected` (+ subclasses), `public`
- `class B extends A` one parent; `super(...)` calls the parent constructor; `super.m()` the parent's version
- `interface Shape { double area(); default String name() { return "shape"; } }` / `class Circle implements Shape`
- `abstract class` can't be made with `new`; may have abstract methods
- `record Point(int x, int y) { }` gives a constructor, `x()`, `y()`, `equals`, `hashCode`, `toString`
- Record check in the constructor: `record Range(int lo, int hi) { Range { if (lo > hi) throw new IllegalArgumentException(); } }`
- `sealed interface Expr permits Num, Add { }` only those classes can implement it
- `if (o instanceof Circle c) { c.radius(); }` test and cast in one step
- `switch (e) { case Num n -> n.value(); case Add a -> eval(a.left()) + eval(a.right()); }` pattern switch over a sealed type
- `@Override` asks the compiler to check you really override something
- Generic class: `class Box<T> { private T item; T get() { return item; } }`; generic method: `static <T> T first(List<T> xs)`
- `List<? extends Number>` read Numbers out; `List<? super Integer>` put Integers in

## Threads
[Thread Javadoc](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Thread.html)

- `Thread t = new Thread(() -> work()); t.start();` run `work` at the same time as the caller (`t.run()` would NOT start a thread)
- `t.join()` wait for `t` to finish (throws `InterruptedException`)
- `Thread.sleep(ms)` / `Thread.currentThread().getName()` / `Thread.startVirtualThread(r)`
- `t.interrupt()` ask it to stop; the thread checks `Thread.interrupted()` or gets `InterruptedException`
- `ExecutorService pool = Executors.newFixedThreadPool(4);` `Future<T> f = pool.submit(() -> compute());` `f.get()` waits for the result; `pool.shutdown();`
- `Executors.newVirtualThreadPerTaskExecutor()` one cheap thread per task
- Fork-join: `class Sum extends RecursiveTask<Long> { protected Long compute() { ... left.fork(); long r = right.compute(); return left.join() + r; } }` then `ForkJoinPool.commonPool().invoke(new Sum(...))`

## Locks and thread-safe types
- `synchronized (lock) { ... }` only one thread at a time runs code holding the same `lock`
- `synchronized` method: locks on `this` (or on the class for `static` methods)
- `lock.wait()` / `lock.notifyAll()` wait for a condition inside a `synchronized (lock)` block; always wait in a `while` loop
- `ReentrantLock l = new ReentrantLock(); l.lock(); try { ... } finally { l.unlock(); }`
- `AtomicInteger n = new AtomicInteger();` `n.incrementAndGet()` / `n.getAndIncrement()` / `n.get()` / `n.compareAndSet(old, new)`
- `ConcurrentHashMap<K, V>` safe map for many threads; use `merge` / `compute` for read-then-write
- `ConcurrentHashMap.newKeySet()` thread-safe set
- `BlockingQueue<T> q = new LinkedBlockingQueue<>();` `q.put(x)` / `q.take()` (waits until there is one)
- `volatile` field: every thread sees the latest write (but `x++` is still not atomic)
- Deadlock: two threads each hold one lock and wait for the other's; always take locks in the same order

## Networking and I/O
- Server: `ServerSocket ss = new ServerSocket(4949); Socket s = ss.accept();` (waits for a client)
- Client: `Socket s = new Socket("localhost", 4949);`
- Read lines: `BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));` `in.readLine()` (`null` at the end)
- Write lines: `PrintWriter out = new PrintWriter(s.getOutputStream(), true);` `out.println(x)` (`true` = flush each line)
- `s.close()` / `ss.close()`; one thread per client lets the server serve several at once
- Files: `Files.readAllLines(Path.of("a.txt"))` / `Files.readString(p)` / `Files.writeString(p, text)` / `Files.lines(p)` a stream
- Keyboard: `Scanner sc = new Scanner(System.in);` `sc.nextInt()` / `sc.nextLine()` / `sc.hasNext()`
- `System.out.println(x)` / `System.out.printf("%d%n", n)` / `System.err.println(x)`
