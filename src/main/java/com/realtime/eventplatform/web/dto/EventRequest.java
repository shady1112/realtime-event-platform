package com.realtime.eventplatform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ingestion payload. The tenant id is NOT part of the request — it comes from the JWT. */
public record EventRequest(
        @NotBlank @Size(max = 128) String type,
        @NotBlank String payload) {}
