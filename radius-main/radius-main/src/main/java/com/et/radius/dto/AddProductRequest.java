package com.et.radius.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class AddProductRequest {
    @NotNull
    private String userName;

    @NotNull
    private String groupName;

    @NotNull
    private String expiration;
}
