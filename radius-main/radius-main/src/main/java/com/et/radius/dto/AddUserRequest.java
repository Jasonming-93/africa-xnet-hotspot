package com.et.radius.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class AddUserRequest {

    @NotNull
    private String userName;

    private String password;


}
