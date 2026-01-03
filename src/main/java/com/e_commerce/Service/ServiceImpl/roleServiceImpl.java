package com.e_commerce.Service.ServiceImpl;

import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.DTO.Role.RoleDTO;
import com.e_commerce.Entity.Role;
import com.e_commerce.Repository.RoleRepository;
import com.e_commerce.Service.RoleService;
import com.e_commerce.util.AppUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class roleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final AppUtil appUtil;

    public roleServiceImpl(RoleRepository roleRepository, AppUtil appUtil) {
        this.roleRepository = roleRepository;
        this.appUtil = appUtil;
    }

    @Override
    public MessageResponse addRole(RoleDTO roleDTO)
    {
        if(roleRepository.existsByRoleNameIgnoreCase(roleDTO.getRoleName())){
            throw new RuntimeException("This role is already exists !");
        }

        Role role = new Role();
        role.setRoleName("ROLE_"+roleDTO.getRoleName().toUpperCase());
        role.setIsDeleted(false);
        role.setIsActive(true);
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(null);

        roleRepository.save(role);

        return new MessageResponse(true, HttpStatus.OK,"Role add successfully");
    }

    @Override
    public DataResponse getRoleById(Integer roleId){
        Role role = roleRepository.findById(roleId)
                .orElseThrow(()-> new RuntimeException("Role not found !"));

        return new DataResponse(true,HttpStatus.OK,appUtil.EntityToRoleDTO(role));
    }

//    @Override
//    public MessageResponse addRoleWithPermission(RoleDTO roleDTO){
//        Role role = roleRepository.findById(roleDTO.getRoleId())
//                .orElseThrow(() -> new ResourceNotFoundException("Role not found !"));
//
//        Set<Permission> permissions = new HashSet<>();
//        for(PermissionDTO permissionDTO : roleDTO.getPermissions()){
//            Permission permission  = permissionRepository.findById(permissionDTO.getPermissionId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Permission not found !"));
//            permissions.add(permission);
//        }
//
//        role.setPermissions(permissions);
//        roleRepository.save(role);
//
//        return new MessageResponse(true,HttpStatus.OK,"Permission assign to Role successfully");
//    }

    @Override
    public ListResponse getAllRoles() {
        List<Role> roles = new ArrayList<>();

        for(Role role : roleRepository.findAll()){
            if(!role.getIsDeleted()){
                roles.add(role);
            }
        }

        if(roles.isEmpty()){
            throw new RuntimeException("Roles not found !");
        }
        return new ListResponse(true,HttpStatus.OK,appUtil.EntityToListRoleDTO(roles));
    }

//    @Override
//    public ListResponse getPermissionByRoleId(Integer roleId){
//        Role role = roleRepository.findById(roleId)
//                .orElseThrow(()-> new ResourceNotFoundException("Role not found !"));
//
//        if(role.getPermissions().isEmpty()){
//            throw new ResourceNotFoundException("Permissions not found !");
//        }
//
//        return new ListResponse(true,HttpStatus.OK,appUtil.EntityToListPermissionDTO(new ArrayList<>(role.getPermissions())));
//    }

    @Override
    public MessageResponse updateRole(Integer roleId,RoleDTO roleDTO){
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found !"));

        if(roleDTO.getRoleName() != null && roleDTO.getRoleName().isEmpty()){
            if(roleRepository.existsByRoleNameIgnoreCase(roleDTO.getRoleName())){
                throw new RuntimeException("Role name already exixts !");
            }
            role.setRoleName(roleDTO.getRoleName() != null ? roleDTO.getRoleName() : null);
        }

        role.setUpdatedAt(LocalDateTime.now());
        roleRepository.save(role);

        return new MessageResponse(true,HttpStatus.OK,"Role updated successufully");
    }

    @Override
    public MessageResponse softDeleteRole(Integer roleId)
    {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found !"));

        if(role.getIsDeleted()){
            throw new RuntimeException("Role already deleted !");
        }

        role.setIsDeleted(true);
        roleRepository.save(role);

        return new MessageResponse(true,HttpStatus.OK,"Role deleted successfully");
    }

//    @Override
//    public ListResponse deleted() {
//
//        List<Role> roleList = new ArrayList<>();
//        for(Role role : roleRepository.findAll()){
//            if(role.getIs_deleted()) {
//                roleList.add(role);
//            }
//        }
//
//        if(roleList.isEmpty()){
//            throw new ResourcesNotFoundException("Role not found !");
//        }
//        return new ListResponse(true,HttpStatus.OK,appUtil.EntityToListRoleDTO(roleList));
//    }

    @Override
    public MessageResponse restoreRole(Integer roleId){
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found !"));

        if(!role.getIsDeleted()){
            throw new RuntimeException("Role not deleted !");
        }

        role.setIsDeleted(false);

        roleRepository.save(role);

        return new MessageResponse(true,HttpStatus.OK,"Role restore successfully");
    }
}
