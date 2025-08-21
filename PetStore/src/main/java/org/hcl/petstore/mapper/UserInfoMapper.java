package org.hcl.petstore.mapper;

import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.model.UserInfo;

public class UserInfoMapper {

    public static UserInfoDto toDto(UserInfo userInfo){
        return new UserInfoDto(userInfo.getUserName(),userInfo.getPassword(),
                userInfo.getRoles());
    }

    public static UserInfo toEntity(UserInfoDto userInfoDto){
        return new UserInfo(userInfoDto.userName(),userInfoDto.password(),
                userInfoDto.roles());
    }
}