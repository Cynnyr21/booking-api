package io.github.cynnyr21.gymbookingapi.domain.gymclass;

import io.github.cynnyr21.gymbookingapi.domain.shared.Email;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GymClass {
    private final GymClassId id;
    private final String name;
    private final String coach;
    private final LocalDateTime startTime;
    private final Capacity capacity;
    private final List<Email> members = new ArrayList<>();

    private GymClass(GymClassId id, String name, String coach, LocalDateTime startTime, Capacity capacity) {
        this.id = id;
        this.name = name;
        this.coach = coach;
        this.startTime = startTime;
        this.capacity = capacity;
    }

    public static GymClass create(String name, String coach, LocalDateTime startTime, Capacity capacity, LocalDateTime now) {
        if (startTime.isBefore(now)) {
            throw new ClassInThePastException();
        }
        return new GymClass(GymClassId.generate(), name, coach, startTime, capacity);
    }

    public static GymClass restore(GymClassId id, String name, String coach, LocalDateTime startTime, Capacity capacity, List<Email> members) {
        GymClass gymClass = new GymClass(id, name, coach, startTime, capacity);
        gymClass.members.addAll(members);
        return gymClass;
    }

    public GymClassId getId() {
        return id;
    }

    public int spotsLeft() {
        return capacity.value() - members.size();
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public String getCoach() {
        return coach;
    }

    public String getName() {
        return name;
    }

    public Capacity getCapacity() {
        return capacity;
    }

    public List<Email> getMembers() {
        return List.copyOf(members);
    }

    public boolean hasStarted(LocalDateTime now) {
        return !startTime.isAfter(now);
    }

    public void book(Email email, LocalDateTime now) {
        if (members.contains(email)) {
            throw new AlreadyBookedException(email);
        }
        if (hasStarted(now)) {
            throw new ClassAlreadyStartedException();
        }
        if (spotsLeft() <= 0) {
            throw new ClassFullException();
        }
        members.add(email);
    }

    public void cancel(Email email) {
        members.remove(email);
    }
}
