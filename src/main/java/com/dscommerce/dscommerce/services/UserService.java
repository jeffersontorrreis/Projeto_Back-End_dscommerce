package com.dscommerce.dscommerce.services;

import com.dscommerce.dscommerce.dto.UserDTO;
import com.dscommerce.dscommerce.entities.Role;
import com.dscommerce.dscommerce.entities.User;
import com.dscommerce.dscommerce.projections.UserDetailsProjection;
import com.dscommerce.dscommerce.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository repository;



    /*Abaixo temos uma logica onde conseguimos capturar o usuario logado pelo token.*/
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetailsProjection> result = repository.searchUserAndRolesByEmail(username);
        if(result.size() == 0){
            throw  new UsernameNotFoundException("User not found");
        }
        User user = new User();
        user.setEmail(username);
        user.setPassword(result.get(0).getPassword());
        for(UserDetailsProjection projection : result){
            user.addRole(new Role(projection.getAuthority(), projection.getRoleId()));
        }
        return user;
    }

    protected User authenticated(){
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Jwt jwtPrincipal = (Jwt) authentication.getPrincipal();
            String username = jwtPrincipal.getClaim("username");
            /*Praticamente o email que esta no token do usuario estamos passando esse email para o "username"*/

            return repository.findByEmail(username).get();
        }
        catch (Exception e){
            throw  new UsernameNotFoundException("User not found");
        }

    }

    @Transactional(readOnly = true)
    public UserDTO getMe(){
        User user = authenticated();
        return new UserDTO(user);
    }
}

