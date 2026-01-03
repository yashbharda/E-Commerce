package com.e_commerce.Service;


import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.DTO.Role.RoleDTO;

public interface RoleService
{
    //add role
    MessageResponse addRole(RoleDTO roleDTO);

    //update role by roleId
    MessageResponse updateRole(Integer roleId, RoleDTO UpdateDTO);

    //soft delete role by roleId
    MessageResponse softDeleteRole(Integer roleId);

    //restore role by roleId
    MessageResponse restoreRole(Integer roleId);


    //get role by roleId
    DataResponse getRoleById(Integer roleId);

    ListResponse getAllRoles();
}
