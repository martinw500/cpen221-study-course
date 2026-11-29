# Trees with any number of children

```video
xdIjxF8zrVo | Maximum depth of n-ary tree || Height of n-ary tree · Kashish Mehndiratta · 7 min
```

By the end of this lesson you can write operations on a tree whose nodes hold a list of children, such as an email thread, by combining recursion with a loop over the children, and check rules that must hold everywhere in the tree.

## Step 1: An email thread is a tree

A binary tree node has exactly two children. Many real trees have any number: a message can get no replies, one reply, or twenty, and each reply can get its own replies. The lecture's example is an email thread:

```text
//  #1 Ana 9:00  Lab 5 is posted
//  +-- #2 Ben 9:12  Is Q3 required?
//  |   +-- #4 Ana 9:30  Yes, all of it.
//  |       +-- #6 Ben 9:41  Thanks!
//  +-- #3 Cy 9:20  When is it due?
//      +-- #5 Dana 9:35  Next Monday.
```

Each `+--` is a reply to the message above it on the left. The datatype has **one** variant, and the recursion sits inside a list:

```text
Message = Message(id: int, author: String, time: int, body: String, replies: List<Message>)
```

Each reply is a whole thread of its own. Times are written as `hhmm`: `941` means 9:41, so a later time is a larger number. In Java the constructor stores `List.copyOf(replies)`, a defensive copy that cannot be changed ([Copies, views and immutable classes](#/m2-mut-3)).

There is no empty class to hold the base case. Instead, the base case is a message with **no replies**. Operations loop over the replies and recurse on each one; for a message with no replies the loop runs zero times, and the recursion stops by itself. Here is one, the total length of every body in the thread:

```java
public int totalChars() {
    int n = body.length();           // this message
    for (Message r : replies) {      // runs zero times when there are no replies
        n += r.totalChars();         // each reply is a whole thread
    }
    return n;
}
```

```quiz
From Lecture 14. There is no Empty variant in this example. Where is the base case?

- [x] A message whose replies list is empty. The recursion stops because every list is finite.
- [ ] There is none, so methods like `totalChars()` need an `if (replies.isEmpty())` check. :: The loop already handles it. With an empty list, the `for` body never runs, so no recursive call happens, and the method just returns this message's part.
- [ ] A reply whose author is the same as the first message's author. :: Authors have nothing to do with where the recursion stops. Only the shape matters: a message with no replies has nothing to recurse on.
- [ ] `null`, which marks the end of the replies list. :: The list has a fixed length, and the `for` loop stops at its end. There is no `null` marker, and `List.copyOf` refuses `null` replies anyway.

> A message with an empty replies list is the base case. Every chain of replies is finite, so every path down the thread ends at a message with no replies, and there the loop simply does nothing.
```

```code
mode: class
title: size()
hint: Follow `totalChars()`: start with this message's part, then loop over the replies and add each one's answer.
hint: This message counts as 1: `int n = 1;`.
hint: Inside the loop: `n += r.size();`. After it: `return n;`.
From Lecture 14. How can we implement `size()`? It returns the number of messages in the thread, this one included. The lecture's thread has 6.

~~~starter
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public int size() {
        return 1 + replies.size();
    }
}
~~~
~~~check
import java.util.*;
class T { static Message m(int id, String a, int time, Message... rs) { return new Message(id, a, time, "", List.of(rs)); } }
Message thread = T.m(1, "Ana", 900, T.m(2, "Ben", 912, T.m(4, "Ana", 930, T.m(6, "Ben", 941))), T.m(3, "Cy", 920, T.m(5, "Dana", 935)));
Check.check("a message with no replies", 1, () -> T.m(7, "Zed", 1000).size());
Check.check("the lecture's thread", 6, () -> thread.size());
Check.check("one message with three replies", 4, () -> T.m(1, "A", 100, T.m(2, "B", 101), T.m(3, "C", 102), T.m(4, "D", 103)).size());
~~~
~~~solution
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public int size() {
        int n = 1;    // this message
        for (Message r : replies) {
            n += r.size();
        }
        return n;
    }
}
~~~
```

## Step 2: Taking the best of the replies

`size()` adds up the replies' answers. Some operations instead keep the **best** one, the "keep the best so far" loop from Module 0. The lecture's `depth()` counts the messages on the longest chain of replies, starting with this one:

```java
public int depth() {
    int deepest = 0;                              // no replies: nothing below
    for (Message r : replies) {
        deepest = Math.max(deepest, r.depth());   // keep the deepest reply so far
    }
    return 1 + deepest;                           // this message, plus the deepest chain below
}
```

A message with no replies has depth `1`. It is the same idea as `height()` on a binary tree, except that the `Math.max` runs over a list of any length instead of over exactly two subtrees.

Pick the starting value with care. `deepest` starts at `0` because "nothing below" really is 0. When you keep the best of real values, such as times, start with this message's own value, so the answer is always a value from the thread.

```quiz
What is `depth()` for this thread?

~~~text
//  #1 Kim 8:00
//  +-- #2 Lee 8:05
//  +-- #3 Max 8:10
//  |   +-- #5 Kim 8:20
//  |   +-- #6 Lee 8:25
//  |       +-- #7 Max 8:40
//  +-- #4 Kim 8:15
~~~

= 4
hint: Find the longest chain from #1 down, following replies, and count the messages on it.
hint: #1, #3, #6, #7.

> The longest chain is #1 → #3 → #6 → #7: four messages. `depth()` at #3 is `1 + max(depth(#5), depth(#6)) = 1 + max(1, 2) = 3`, and at #1 it is `1 + max(1, 3, 1) = 4`. The number of replies (#1 has three) does not matter, only the longest chain.
```

```code
mode: class
title: The latest message
hint: Start with this message's own time: `int best = time;`. Never start at `0`.
hint: Loop over the replies and keep the larger: `best = Math.max(best, r.latest());`.
hint: Return `best` after the loop. A message with no replies returns its own time.
Write `int latest()`: the latest time of any message in the thread, this one included.

~~~starter
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public int latest() {
        throw new UnsupportedOperationException("write this");
    }
}
~~~
~~~check
import java.util.*;
class T { static Message m(int id, String a, int time, Message... rs) { return new Message(id, a, time, "", List.of(rs)); } }
Message thread = T.m(1, "Ana", 900, T.m(2, "Ben", 912, T.m(4, "Ana", 930, T.m(6, "Ben", 941))), T.m(3, "Cy", 920, T.m(5, "Dana", 935)));
Check.check("a message with no replies, at 7:15", 715, () -> T.m(1, "Zed", 715).latest());
Check.check("the lecture's thread", 941, () -> thread.latest());
Check.check("the latest is in the first of three replies", 1300, () -> T.m(1, "A", 900, T.m(2, "B", 1300), T.m(3, "C", 1000), T.m(4, "D", 1100)).latest());
~~~
~~~solution
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public int latest() {
        int best = time;
        for (Message r : replies) {
            best = Math.max(best, r.latest());
        }
        return best;
    }
}
~~~
```

## Step 3: Collecting, and stopping early

Two more from the lecture. `participants()` returns everyone who wrote at least one message in the thread. Each reply's thread hands back its own set, and `addAll` pours it into this one. A `Set` keeps each name once, however many messages that person wrote:

```java
public Set<String> participants() {
    Set<String> people = new HashSet<>();
    people.add(author);
    for (Message r : replies) {
        people.addAll(r.participants());
    }
    return people;
}
```

`contains(id)` asks a yes/no question, so it can **stop early**: as soon as one reply's thread says yes, the answer is yes, and the other replies need not be searched. Only after the loop has asked every reply, and all said no, is the answer no. So `return true` goes inside the loop, guarded by an `if`, and `return false` goes after it.

```code
mode: class
title: contains(id)
hint: First check this message: if `this.id == id`, return `true`.
hint: Loop over the replies. Inside the loop, return `true` only if `r.contains(id)` is true. Do not return the result of a reply that said no.
hint: After the loop, every reply said no: `return false;`.
From Lecture 14. Write `boolean contains(int id)`: is there a message with this id in this thread?

~~~starter
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public boolean contains(int id) {
        return this.id == id;
    }
}
~~~
~~~check
import java.util.*;
class T { static Message m(int id, String a, int time, Message... rs) { return new Message(id, a, time, "", List.of(rs)); } }
Message thread = T.m(1, "Ana", 900, T.m(2, "Ben", 912, T.m(4, "Ana", 930, T.m(6, "Ben", 941))), T.m(3, "Cy", 920, T.m(5, "Dana", 935)));
Check.check("thread.contains(1), the top message", true, () -> thread.contains(1));
Check.check("thread.contains(6), deep in the first reply", true, () -> thread.contains(6));
Check.check("thread.contains(5), in the second reply", true, () -> thread.contains(5));
Check.check("thread.contains(7)", false, () -> thread.contains(7));
~~~
~~~solution
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public boolean contains(int id) {
        if (this.id == id) {
            return true;
        }
        for (Message r : replies) {
            if (r.contains(id)) {
                return true;
            }
        }
        return false;
    }
}
~~~
```

```quiz
This version of `contains` compiles. On the lecture's thread, which call gives the wrong answer?

~~~java
public boolean contains(int id) {
    if (this.id == id) return true;
    for (Message r : replies) {
        return r.contains(id);
    }
    return false;
}
~~~

- [x] `thread.contains(5)`
- [ ] `thread.contains(1)` :: `#1` is this message, so the first line returns `true` before the loop starts. That is right.
- [ ] `thread.contains(6)` :: `#6` is in the first reply's thread (`#2`, then `#4`, then `#6`), and the loop does look in the first reply, so it returns `true`.
- [ ] `thread.contains(7)` :: There is no `#7`, and every path this version takes says no, so `false` is right, if only by luck.

> The `return` inside the loop ends the method on the first pass, whatever the first reply says. So only the first reply (`#2`) is ever searched. `#5` is under the second reply (`#3`), which is never reached, and the method says `false`. Return from inside the loop only when the answer is yes.
```

## Step 4: Rules that hold everywhere

The lecture's rep invariant for a thread ([The rep invariant](#/m2-ri-1)):

1. No field is null, and no reply is null.
2. Every reply is later than the message it replies to.

`checkRep()` checks the rules for this message and its direct replies, then **recurses** into each reply, so the same check runs at every message in the thread:

```java
private void checkRep() {
    assert author != null && body != null;
    for (Message r : replies) {
        assert r.time > this.time;
        r.checkRep();                // recurse
    }
}
```

Rule 2 compares a message only with its direct replies: it is a **local** rule ([Helpers on the interface](#/m3-tree-3), Step 4). Checked at every message, it chains down, so the whole thread ends up in time order.

A **global** rule needs information from the whole thread at once, so collect it with a helper first. With one class, the helper can be `private`: `r` has type `Message`, and a class's private methods may be called on any object of that class. (On a binary tree the helper had to be in the interface, because `left` had the interface's type.)

```quiz
From Lecture 14 (Think at home). Add two rules to the rep invariant of a thread: 3. Ids are unique in the whole thread. 4. No Message object appears twice. How would checkRep() check them? Is comparing each message with its direct replies still enough?

- [x] No. Two messages with the same id can sit in different branches, so collect every id in the whole thread into one list (with a helper) and check that it has no repeats; do the same with the objects themselves for rule 4.
- [ ] Yes. Check that no reply has the same id as its parent, then recurse. :: That only compares neighbours. In the lecture's thread, `#4` (under `#2`) and `#5` (under `#3`) never meet as parent and reply, so two equal ids there would slip through.
- [ ] Yes. Check that the replies of each message have different ids from each other, then recurse. :: Siblings are only one kind of pair. A reply deep in one branch and a message deep in another are never siblings.

> Rules 3 and 4 are global: the two clashing messages can be anywhere, so no message sees both by looking at its direct replies. Gather the ids (or the objects) from the whole thread in one place, then check once. For rule 4, "the same object" means `==`, not `equals`, so it needs an identity check, but the shape of the solution is the same.
```

```code
mode: class
title: No replying to yourself
hint: The rule at this message: no direct reply has the same author as this message. Compare with `r.author.equals(author)`.
hint: The rule must hold everywhere: also return `false` if `!r.noSelfReplies()`.
hint: Inside the loop: `if (r.author.equals(author) || !r.noSelfReplies()) return false;` and after the loop `return true;`.
Write `boolean noSelfReplies()`: true if and only if, everywhere in the thread, no message has a direct reply written by its own author. (Ana may reply to Ben's reply to Ana; she may not reply straight to herself.)

~~~starter
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public boolean noSelfReplies() {
        for (Message r : replies) {
            if (r.author.equals(author)) return false;
        }
        return true;
    }
}
~~~
~~~check
import java.util.*;
class T { static Message m(int id, String a, int time, Message... rs) { return new Message(id, a, time, "", List.of(rs)); } }
Message thread = T.m(1, "Ana", 900, T.m(2, "Ben", 912, T.m(4, "Ana", 930, T.m(6, "Ben", 941))), T.m(3, "Cy", 920, T.m(5, "Dana", 935)));
Check.check("the lecture's thread", true, () -> thread.noSelfReplies());
Check.check("Ana replies straight to Ana", false, () -> T.m(1, "Ana", 900, T.m(2, "Ana", 905)).noSelfReplies());
Check.check("Cy replies to Cy, two levels down", false, () -> T.m(1, "Ana", 900, T.m(2, "Ben", 905), T.m(3, "Cy", 910, T.m(4, "Cy", 915))).noSelfReplies());
~~~
~~~solution
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public boolean noSelfReplies() {
        for (Message r : replies) {
            if (r.author.equals(author) || !r.noSelfReplies()) return false;
        }
        return true;
    }
}
~~~
```

```code
mode: class
title: Unique ids
hint: Write a private helper `private void collectIds(List<Integer> out)` that adds this message's `id`, then calls `r.collectIds(out)` for each reply.
hint: In `idsUnique()`, make `List<Integer> ids = new ArrayList<>();` and call `collectIds(ids);`.
hint: Then `return new HashSet<>(ids).size() == ids.size();`: a set drops repeats, so it is smaller only if some id appeared twice.
Write `boolean idsUnique()`: true if and only if no id appears more than once anywhere in the thread. This is the lecture's rule 3, a global rule, so collect first and check once.

~~~starter
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public boolean idsUnique() {
        for (Message r : replies) {
            if (r.id == id || !r.idsUnique()) return false;
        }
        return true;
    }
}
~~~
~~~check
import java.util.*;
class T { static Message m(int id, String a, int time, Message... rs) { return new Message(id, a, time, "", List.of(rs)); } }
Message thread = T.m(1, "Ana", 900, T.m(2, "Ben", 912, T.m(4, "Ana", 930, T.m(6, "Ben", 941))), T.m(3, "Cy", 920, T.m(5, "Dana", 935)));
Check.check("the lecture's thread", true, () -> thread.idsUnique());
Check.check("a reply with its parent's id", false, () -> T.m(1, "A", 900, T.m(1, "B", 905)).idsUnique());
Check.check("id 4 in two different branches", false, () -> T.m(1, "A", 900, T.m(2, "B", 905, T.m(4, "C", 910)), T.m(3, "D", 906, T.m(4, "E", 920))).idsUnique());
Check.check("two sibling replies with the same id", false, () -> T.m(1, "A", 900, T.m(2, "B", 905), T.m(2, "C", 906)).idsUnique());
~~~
~~~solution
import java.util.*;

final class Message {
    private final int id;
    private final String author;
    private final int time;      // hhmm: 941 = 9:41
    private final String body;
    private final List<Message> replies;

    Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);
    }

    public boolean idsUnique() {
        List<Integer> ids = new ArrayList<>();
        collectIds(ids);
        return new HashSet<>(ids).size() == ids.size();
    }

    private void collectIds(List<Integer> out) {
        out.add(id);
        for (Message r : replies) {
            r.collectIds(out);
        }
    }
}
~~~
```

## Step 5: Put it together: the Post exercise

This Gradle exercise has the same shape as the email-thread question in the Quiz 3 practice set (PR3): one class, a list of replies, and a validity check that mixes local and global rules.

```text
Post = Post(author: String, time: int, replies: List<Post>)
```

`time` here is minutes since the thread opened. You write `depth`, `countBy`, `participants` and `isValid`. `isValid` has three rules, and each must hold everywhere in the thread: two local ones (a post against its own replies, and its replies against each other) and one global one (no two posts anywhere share a time). You will want a private helper for the global rule, as in `idsUnique`.

```exercise
title: One-class tree: depth, countBy, participants, isValid
file: src/main/java/practice/recursion/Post.java
smoke: practice.recursion.PostSmokeTest
grade: practice.recursion.PostGradeTest
solution: solutions/Post.java
```

## Recap

- A node with a **list** of children (`replies: List<Message>`) is still a recursive type. Loop over the children and recurse on each.
- The base case is a node with an empty list: the loop runs zero times, so no `if` is needed.
- Add up the children's answers (`size`), keep the best (`depth`, `latest`, starting from a real value), collect into a `Set` (`participants`), or stop early with `return true` inside the loop and `return false` after it (`contains`).
- Local rules (a message against its direct replies) are checked at each message and recursed, so they hold everywhere. Global rules (unique ids) need everything collected in one place first.
- With one class, a recursive helper can be `private`, because every child has the class's own type.
