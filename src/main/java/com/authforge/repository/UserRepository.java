package com.authforge.repository;
 
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.authforge.entity.UserVO;

@Repository
public interface UserRepository extends JpaRepository<UserVO, Long> {
	
	Optional<UserVO> findByMail(String userName); 
}
