package com.gestioncommercial.repository;

import com.gestioncommercial.entity.User;
import java.util.Optional;

public interface UserRepository {
    
    Optional<User> authenticate(String login, String password);
    
    Optional<User> findById(int id);
   
    Optional<User> findByLogin(String login);
}
