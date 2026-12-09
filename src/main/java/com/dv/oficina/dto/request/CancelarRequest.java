package com.dv.oficina.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelarRequest(
        @NotBlank @Size(max = 300) String motivo
) {}