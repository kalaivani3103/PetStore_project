package org.hcl.petstore.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Ensure this import is present for @Slf4j
import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.mapper.UserInfoMapper;
import org.hcl.petstore.model.UserInfo;
import org.hcl.petstore.repository.UserInfoRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException; // Import this
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j // Make sure you have lombok enabled for this
@AllArgsConstructor
public class UserInfoService{

//    @Autowired
    private final UserInfoRepository userInfoRepository;

//    @Autowired
    public final PasswordEncoder passwordEncoder;

//    @Autowired
    private final AuthenticationManager authenticationManager;

//    @Autowired
    private final JWTService jwtService;

    public UserInfoDto createuser(UserInfoDto userInfoDto) {
        UserInfo userInfo = UserInfoMapper.toEntity(userInfoDto);
        userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
        userInfoRepository.save(userInfo);
        return UserInfoMapper.toDto(userInfo);
    }

    public String getUserInfo(UserInfoDto userInfoDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userInfoDto.userName(), userInfoDto.password()));
            if(authentication.isAuthenticated()) {
                log.info("User {} authenticated successfully.", userInfoDto.userName());
                return jwtService.generateToken(userInfoDto.userName());
            } else {
                log.warn("Authentication failed for user {} - not authenticated after manager call.", userInfoDto.userName());
                return "Failed to create a Jwt token.";
            }
        } catch (AuthenticationException e) {
            log.error("Authentication failed for user {}: {}", userInfoDto.userName(), e.getMessage());
            return "Failed to create a Jwt token.";
        }
    }
}