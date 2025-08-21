package org.hcl.petstore.repository;

import org.hcl.petstore.model.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserInfoRepository extends JpaRepository<UserInfo,String> {

    Optional<UserInfo> findByUserName(String userName);
}
