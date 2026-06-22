package com.wake.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "驳回交付请求", description = "雇主驳回交付时填写的原因")
public record RejectDeliveryRequest(@NotBlank @Size(max = 1000) String reason) {
}
