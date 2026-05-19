package com.ganesh.voteapplication.service.impl;

import com.ganesh.voteapplication.dto.UserDTO;
import com.ganesh.voteapplication.exceptions.ResourceAlreadyExistsException;
import com.ganesh.voteapplication.exceptions.ResourceNotFoundException;
import com.ganesh.voteapplication.models.User;
import com.ganesh.voteapplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.userRepository.findByEmail(username).orElseThrow(()-> new ResourceNotFoundException("User not found with an email : "+username));
    }

    public UserDTO signUp(User user) {
        Optional<User> optionalUser = userRepository.findByEmail(user.getEmail());
        if (optionalUser.isPresent()) {
            throw new ResourceAlreadyExistsException("User already exists with email : "+user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User createdUser = this.userRepository.save(user);
        return this.modelMapper.map(createdUser, UserDTO.class);
    }

    public User getUserById(Long id) {
        return this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with an id : " + id));
    }

}
