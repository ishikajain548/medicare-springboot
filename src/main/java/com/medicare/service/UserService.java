package com.medicare.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicare.entity.User;
import com.medicare.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findByRole("ROLE_USER");
    }


    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }


	public void save(User user) {
	userRepository.save(user);
		
	}
}

