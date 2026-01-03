package com.e_commerce.Controller;

import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.DTO.Role.RoleDTO;
import com.e_commerce.Service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/role")
public class RoleController
{
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    //add role
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<MessageResponse> addRole(@Valid @RequestBody RoleDTO roleDTO)
    {
        return new ResponseEntity<>(roleService.addRole(roleDTO), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/update/{roleId}")
    public ResponseEntity<MessageResponse> updateRole(@PathVariable Integer roleId, @Valid @RequestBody RoleDTO updateDTO)
    {
        return new ResponseEntity<>(roleService.updateRole(roleId,updateDTO),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/delete/{roleId}")
    public ResponseEntity<MessageResponse> deleteRole(@PathVariable Integer roleId)
    {
        return new ResponseEntity<>(roleService.softDeleteRole(roleId),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/restore/{roleId}")
    public ResponseEntity<MessageResponse> restoreRole(@PathVariable Integer roleId)
    {
        return new ResponseEntity<>(roleService.restoreRole(roleId),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/getRoleById/{roleId}")
    public ResponseEntity<DataResponse> getRoleById(@PathVariable Integer roleId)
    {
        return new ResponseEntity<>(roleService.getRoleById(roleId),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/AllRoles")
    public ResponseEntity<ListResponse> getAllRoles()
    {
        return new ResponseEntity<>(roleService.getAllRoles(),HttpStatus.OK);
    }
}
