package org.hcl.petstore.controller;

import lombok.AllArgsConstructor;
import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.service.UserInfoService;
import org.hcl.petstore.validation.ValidationGroups;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user-info")
@AllArgsConstructor
public class UserInfoController {
    private final UserInfoService userInfoService;


    @PostMapping("/register")
    public ResponseEntity<String> createUserInfo(@Validated(ValidationGroups.OnRegister.class) @RequestBody UserInfoDto userInfoDto) {
        UserInfoDto userInfoDto1 = userInfoService.createuser(userInfoDto);

        if (userInfoDto1 == null) {
            return new ResponseEntity<>("User creation failed: service returned null", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>("User " + userInfoDto1.userName() +
                " is created successfully", HttpStatus.CREATED);

    }

    @PostMapping("/login")
    public ResponseEntity<String> getUserInfo(@Validated(ValidationGroups.OnLogin.class) @RequestBody UserInfoDto userInfoDto) {
        return new ResponseEntity<>(userInfoService.getUserInfo(userInfoDto), HttpStatus.OK);
    }


}
