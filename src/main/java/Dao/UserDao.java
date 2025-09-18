package Dao;

import Entity.User;

public interface UserDao {
    User findById(int id);
    User findByUsername(String username);
    User findByUsernamePassword(String username, String password);
    User findByEmail(String email);
    int create(User u);
    void updateProfile(int id, String fullName, String phone, String imageFileName);
}
