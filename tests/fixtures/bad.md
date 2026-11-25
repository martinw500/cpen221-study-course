# Bad lesson

## Step 1: add

```code
title: add
~~~starter
static int add(int a, int b) { return a + b; }
~~~
~~~check
Check.check("2+3", 5, () -> add(2, 3));
~~~
~~~solution
static int add(int a, int b) { return a + b; }
~~~
```

```code
title: sub
~~~starter
static int sub(int a, int b) { return 0; }
~~~
~~~check
Check.check("5-3", 2, () -> sub(5, 3));
~~~
~~~solution
static int sub(int a, int b) { return a + b; }
~~~
```

```quiz
What is 1 + 1?
- [ ] 1
- [x] 2
```

This sentence was copied from a student submission text.
