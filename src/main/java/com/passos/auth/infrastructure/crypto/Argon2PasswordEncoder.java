package com.passos.auth.infrastructure.crypto;

import com.passos.auth.domain.PasswordEncoder;
import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

public class Argon2PasswordEncoder implements PasswordEncoder {

    private final Argon2 argon2 = Argon2Factory.create();

    @Override
    public String encode(String rawPassword) {
        char[] passwordChars = rawPassword.toCharArray();
        try {
            return argon2.hash(2, 65536, 1, passwordChars);
        } finally {
            argon2.wipeArray(passwordChars);
        }
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        char[] passwordChars = rawPassword.toCharArray();
        try {
            return argon2.verify(encodedPassword, passwordChars);
        } finally {
            argon2.wipeArray(passwordChars);
        }
    }
}
