package practice.exam.jobs;

/** A robot that is just an id. Provided: do not change. Equality is by id (it is a record). */
public record SimpleRobot(int id) implements Robot {
    @Override
    public int getId() {
        return id;
    }
}
