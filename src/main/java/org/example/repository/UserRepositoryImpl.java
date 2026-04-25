package org.example.repository;

import org.example.entity.User;

public class UserRepositoryImpl extends BaseRepository<User, Long> implements UserRepository {
    public UserRepositoryImpl() {
        super(User.class);
    }
}
