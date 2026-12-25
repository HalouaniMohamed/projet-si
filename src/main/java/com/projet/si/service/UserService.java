package com.projet.si.service;

import com.projet.si.dto.UserRequest;
import com.projet.si.dto.UserResponse;
import com.projet.si.dto.UserSummary;
import com.projet.si.entities.User;
import com.projet.si.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public Page<UserSummary> listUsers(int page, int size) {
        return userRepository.findAllProjectedBy(PageRequest.of(page, size, Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return userMapper.toResponse(find(id));
    }

    public UserResponse createUser(UserRequest request) {
        User user = new User();
        userMapper.copy(request, user);
        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse updateUser(Long id, UserRequest request) {
        User user = find(id);
        userMapper.copy(request, user);
        // No save() here: Hibernate writes the changes of a loaded user when the transaction ends.
        return userMapper.toResponse(user);
    }

    public void deleteUser(Long id) {
        userRepository.delete(find(id));
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}
