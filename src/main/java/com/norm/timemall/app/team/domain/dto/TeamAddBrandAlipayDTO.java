package com.norm.timemall.app.team.domain.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

@Data
public class TeamAddBrandAlipayDTO {
    @NotBlank(message = "payeeAccount required")
    @Length(message = "payeeAccount length must in range {min}-{max}",min = 1,max = 200)
    private String payeeAccount;

    @NotBlank(message = "payeeRealName required")
    @Length(message = "payeeRealName length must in range {min}-{max}",min = 1,max = 200)
    private String payeeRealName;

}
