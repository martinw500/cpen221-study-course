package practice.basics;

public final class Basics {
    private Basics() { }

    public static int countVowels(String s) {
        int count = 0;
        for (char c : s.toLowerCase().toCharArray()) {
            if ("aeiou".indexOf(c) >= 0) {
                count++;
            }
        }
        return count;
    }

    public static int[] reversed(int[] a) {
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[a.length - 1 - i];
        }
        return out;
    }

    public static int secondLargest(int[] a) {
        int largest = Integer.MIN_VALUE;
        for (int v : a) {
            largest = Math.max(largest, v);
        }
        int second = Integer.MIN_VALUE;   // safe: the precondition promises a smaller value exists
        for (int v : a) {
            if (v < largest && v > second) {
                second = v;
            }
        }
        return second;
    }

    public static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String word : name.trim().split(" +")) {   // " +" means one or more spaces
            out.append(Character.toUpperCase(word.charAt(0)));
        }
        return out.toString();
    }

    public static boolean isLeapYear(int year) {
        if (year % 400 == 0) {
            return true;
        }
        if (year % 100 == 0) {
            return false;
        }
        return year % 4 == 0;
    }
}
