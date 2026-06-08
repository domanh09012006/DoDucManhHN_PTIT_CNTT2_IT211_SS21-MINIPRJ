package com.session21_mini_project.repository;

import com.session21_mini_project.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    @Autowired
    private DataStore dataStore;

    public List<User> findAll() {
        return dataStore.users.stream().toList();
    }

    public Optional<User> findById(Long id) {
        return dataStore.users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return dataStore.users.stream()
                .filter(user -> user.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public User save(User user) {
        if (user.getId() == null) {
            long nextId = dataStore.users.stream()
                    .mapToLong(User::getId)
                    .max()
                    .orElse(0L) + 1;
            user.setId(nextId);
            dataStore.users.add(user);
        } else {
            // Update
            deleteById(user.getId());
            dataStore.users.add(user);
        }
        return user;
    }

    public void deleteById(Long id) {
        dataStore.users.removeIf(user -> user.getId().equals(id));
    }
}
