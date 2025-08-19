package com.example.ForoAD.service;

import com.example.ForoAD.entity.User;
import com.example.ForoAD.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAuthService implements UserDetailsService {
    private final UserRepository users;
    public UserAuthService(UserRepository users){
        this.users = users;
    }
    @Override
    public UserDetails loadUserByUsername (String email) throws UsernameNotFoundException{
        User u = users.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("Usuario no encontrado: "+email));

        var auths = List.of(new SimpleGrantedAuthority("Role_"+u.getRole().name()));

        return new org.springframework.security.core.userdetails.User(u.getEmail(),u.getPasswordHash(),auths);
    }
}
