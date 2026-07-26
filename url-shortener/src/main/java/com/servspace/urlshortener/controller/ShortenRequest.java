package com.servspace.urlshortener.controller;

import jakarta.validation.constraints.NotBlank;

public class ShortenRequest {

    @NotBlank(message = "longUrl must not be blank")
    private String longUrl;

    public String getLongUrl() {
        return longUrl;
    }

    public void setLongUrl(String longUrl) {
        this.longUrl = longUrl;
    }
}
