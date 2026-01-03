package com.e_commerce.Service.ServiceImpl;

import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.DTO.UserDTO;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.UserRepository;
import com.e_commerce.Service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public UserDTO convertToDTO(User user) {
        return mapper.map(user, UserDTO.class);
    }

    @Override
    public MessageResponse saveUser(UserDTO dto) {
        // Encrypt password before saving
        dto.setPassword(passwordEncoder.encode(dto.getPassword()));

        if(userRepo.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Email already exists");
        }


        // Handle roles correctly
        String role = dto.getRole();
        if (role == null || role.isBlank()) {
            dto.setRole("ROLE_USER");
        } else {
            role = role.toUpperCase();
            if (!role.startsWith("ROLE_")) {
                role = "ROLE_" + role;
            }
            dto.setRole(role);
        }

        // Save and map back to DTO
        User user=mapper.map(dto,User.class);
        userRepo.save(user);
        return new MessageResponse(true, HttpStatus.OK,"User Registered");
    }

    @Override
    public ListResponse getAllUser() {
        List<User> users = userRepo.findAll();
        List<UserDTO> userDTOList = new ArrayList<>();
        for (User user : users) {
            userDTOList.add(convertToDTO(user));
        }
        if(users.isEmpty()){
            return new ListResponse(true,HttpStatus.OK, Collections.emptyList());
        }
        return new ListResponse(true,HttpStatus.OK,userDTOList);
    }

    @Override
    public MessageResponse updateUserById(User user,User authenticationUser)
    {
        String email= authenticationUser.getEmail();
        User currentUser=userRepo.findByEmail(email).orElseThrow(()-> new RuntimeException("User not found."));

//        User existingUser=userRepo.findById(id).orElse(null);
//        if(existingUser==null){
//            throw new RuntimeException("User not found");
//        }
        user.setId(currentUser.getId());
        userRepo.save(user);
        return new MessageResponse(true, HttpStatus.OK,"User details updated successfully");
    }

    @Override
    public MessageResponse deleteById(User authenticationUser) {
        String email= authenticationUser.getEmail();
        User currentUser=userRepo.findByEmail(email).orElseThrow(()-> new RuntimeException("User not found."));

        if (!userRepo.existsById(currentUser.getId())) {
            throw new RuntimeException("User not found");
        }
        userRepo.deleteById(currentUser.getId());
        return new MessageResponse(true, HttpStatus.OK, "User deleted successfully");
    }

    @Override
    public DataResponse getUserById(User authenticationUser)
    {

        String email= authenticationUser.getEmail();
        User currentUser=userRepo.findByEmail(email).orElseThrow(()-> new RuntimeException("User not found."));

        UserDTO userDTO=convertToDTO(currentUser);
        return new DataResponse(true, HttpStatus.OK,userDTO);
    }

//    @Override
//    public Optional<User> login(String email, String password) {
//        Optional<User> optionalUser = userRepo.findByEmail(email);
//        if (optionalUser.isPresent()) {
//            User user = optionalUser.get();
//            if (passwordEncoder.matches(password, user.getPassword())) {
//                return Optional.of(user);
//            }
//        }
//        return Optional.empty();
//    }
}
