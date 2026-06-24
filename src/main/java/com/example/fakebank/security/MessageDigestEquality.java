package com.example.fakebank.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

final class MessageDigestEquality {

    private MessageDigestEquality() {
    }

    static boolean isEqual(String left, String right) {
        return MessageDigest.isEqual(
                left.getBytes(StandardCharsets.UTF_8),
                right.getBytes(StandardCharsets.UTF_8)
        );
    }
}
