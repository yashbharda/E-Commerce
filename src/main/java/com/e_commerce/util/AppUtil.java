package com.e_commerce.util;

import com.e_commerce.DTO.LoginResponseDto;
import com.e_commerce.DTO.Role.RoleDTO;
import com.e_commerce.Entity.Role;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AppUtil {

    private final BCryptPasswordEncoder passwordEncoder;

    private static UserRepository userRepository;

    public AppUtil(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    //User Entity to LoginObjDTO
    public LoginResponseDto userToLoginObjDTO(User user, String token) {
        LoginResponseDto dto = new LoginResponseDto();
        dto.setUserId(user.getId() != null ? user.getId() : null);
        dto.setName(user.getName() != null ? user.getName() : null);
        dto.setEmail(user.getEmail() != null ? user.getEmail() : null );
        dto.setMobile(user.getPhone() != null ? user.getPhone() : null);
        dto.setRole(user.getRole() != null ? user.getRole().getRoleName() : null);
        dto.setAuthToken(token != null ? "Bearer "+token : null);
        return dto;
    }


    public RoleDTO EntityToRoleDTO(Role role){
        RoleDTO roleDTO = new RoleDTO();
        roleDTO.setRoleId(role.getRoleId() != null ? role.getRoleId() : null);
        roleDTO.setRoleName(role.getRoleName() != null ? role.getRoleName() : null);
        return roleDTO;
    }

    public List<RoleDTO> EntityToListRoleDTO(List<Role> roles){
        List<RoleDTO> roleDTOs = new ArrayList<>();

        for(Role role : roles){
            roleDTOs.add(EntityToRoleDTO(role));
        }
        return roleDTOs;
    }


}
