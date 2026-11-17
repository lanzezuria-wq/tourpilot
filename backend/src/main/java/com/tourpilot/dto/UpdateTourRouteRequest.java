package com.tourpilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateTourRouteRequest (
        @NotBlank(message = "线路名称不能为空")
        @Size(max = 100, message = "线路名称不能超过100个字符")
        String name,

        @NotBlank(message = "目的地不能为空")
        @Size(max = 100, message = "目的地不能超过100个字符")
        String destination,

        @NotNull(message = "旅游天数不能为空")
        @Positive(message = "旅游天数必须大于0")
        Integer days
){



}
