package com.projet.si.service;

import com.projet.si.dto.UserRequest;
import com.projet.si.dto.UserResponse;
import com.projet.si.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct writes the code of this interface during the build.
 * With ReportingPolicy.ERROR, a field that has no match stops the build.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    UserResponse toResponse(User user);

    /** Copies the request into the user. A section that the request does not have becomes null. */
    void copy(UserRequest request, @MappingTarget User user);
}
