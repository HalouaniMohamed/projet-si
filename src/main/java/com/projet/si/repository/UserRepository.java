package com.projet.si.repository;

import com.projet.si.dto.UserSummary;
import com.projet.si.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Reads only the three columns of the summary, not the whole record. */
    Page<UserSummary> findAllProjectedBy(Pageable pageable);
}
