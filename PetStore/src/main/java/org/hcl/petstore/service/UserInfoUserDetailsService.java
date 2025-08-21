package org.hcl.petstore.service;

import lombok.AllArgsConstructor;
import org.hcl.petstore.mapper.UserInfoUserDetailsMapper;
import org.hcl.petstore.model.UserInfo;
import org.hcl.petstore.repository.UserInfoRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserInfoUserDetailsService implements UserDetailsService {

//    @Autowired
    private final UserInfoRepository userInfoRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserInfo> userInfo = userInfoRepository.findByUserName(username);


        return userInfo.map(UserInfoUserDetailsMapper::new)
                .orElseThrow(() -> new UsernameNotFoundException("User "+username+"not Found"));
    }
}
