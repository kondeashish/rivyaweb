package com.rivya.web.repository.publicsite;

/** Product image reference without the image bytes. */
public record ImageRef(Long id, String altText, Long productId) {}
