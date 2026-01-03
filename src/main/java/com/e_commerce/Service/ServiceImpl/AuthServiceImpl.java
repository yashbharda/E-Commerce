package com.e_commerce.Service.ServiceImpl;


import com.e_commerce.Config.jwt.JwtService;
import com.e_commerce.DTO.LoginDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.UserRepository;
import com.e_commerce.Service.AuthService;
import com.e_commerce.util.AppUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService
{
    private final AuthenticationManager manager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final AppUtil appUtil;

    //login user and admin and seller
    public DataResponse login(LoginDTO loginDTO)
    {

        doAuthenticate(loginDTO.getEmail(),loginDTO.getPassword());

        User user=userRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(()-> new RuntimeException("User not found."));

        UserDetails userDetails=userDetailsService.loadUserByUsername(loginDTO.getEmail());

        String token=this.jwtService.generateToken(user.getEmail());
        user.setAuthToken(token);
        userRepository.save(user);

        return new DataResponse(true, HttpStatus.OK,appUtil.userToLoginObjDTO(user,token));
    }

    @Override
    public MessageResponse logout(String authHeader){
        String token = authHeader.substring(7); // remove "Bearer "
        User user = userRepository.findByAuthToken(token);
        if(user == null){
            throw new RuntimeException("User not found!");
        }
        // Invalidate the token
        user.setAuthToken(null);
        userRepository.save(user);
        return new MessageResponse(true, HttpStatus.OK,"Logout successfully");
    }

    private void doAuthenticate(String email, String password) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(email, password);
        try {
            Authentication authenticate = manager.authenticate(authToken);
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Authentication failed: " + e.getMessage());
        } catch (AuthenticationException e) {
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }
}
