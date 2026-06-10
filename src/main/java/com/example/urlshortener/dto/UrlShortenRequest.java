package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UrlShortenRequest {

    @NotBlank(message = "URL cannot be blank")
    @Pattern(
        regexp = "^https?://.+",
        message = "URL must start with http:// or https://"
    )
    private String url;

    @Pattern(
        regexp = "^[a-zA-Z0-9_-]{3,10}$",
        message = "Custom alias must be alphanumeric, containing 3 to 10 characters (including underscores and hyphens)"
    )
    private String customAlias;
}
