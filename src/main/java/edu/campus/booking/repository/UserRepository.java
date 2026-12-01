package edu.campus.booking.repository;

import edu.campus.booking.model.User;

public final class UserRepository extends InMemoryRepository<User> {
    public UserRepository() {
        super(User::getId);
    }
}
