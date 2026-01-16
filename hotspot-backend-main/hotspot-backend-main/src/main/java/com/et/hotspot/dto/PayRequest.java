package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Getter
@Setter
@ToString
public class PayRequest  implements Serializable {

    private String uniName;

//    private Integer userId;

//    @NotBlank(message = "Please input phone number.")
    private String phoneNumber;
//    @NotNull
    private Integer productId;
//    @NotBlank
    private String mac;
//    @NotBlank
    private String ip;

    private Integer isUsePoint;
}
