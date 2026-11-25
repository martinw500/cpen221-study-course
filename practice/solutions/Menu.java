package practice.adts;

import java.util.ArrayList;
import java.util.List;

public final class Menu {
    private final List<String> dishes;

    public Menu(List<String> dishes) {
        ArrayList<String> copy = new ArrayList<>();
        for (String dish : dishes) {
            if (!copy.contains(dish)) {
                copy.add(dish);
            }
        }
        this.dishes = List.copyOf(copy);
    }

    public List<String> dishes() {
        return dishes;
    }

    public boolean contains(String dish) {
        return dishes.contains(dish);
    }

    public Menu with(String dish) {
        if (dishes.contains(dish)) {
            return this;
        }
        ArrayList<String> next = new ArrayList<>(dishes);
        next.add(dish);
        return new Menu(next);
    }
}
