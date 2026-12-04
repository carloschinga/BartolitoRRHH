package com.bartolito.rrhh.service;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.stereotype.Service;

@Service
public class TwoFactorService {

    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    public String generarSecret() {
        return gAuth.createCredentials().getKey();
    }

    public boolean validarCodigo(String secret, int codigo) {
        return gAuth.authorize(secret, codigo);
    }

    public String generarOtpUrl(String appName, String user, String secret) {
        return String.format(
                "otpauth://totp/%s:%s?secret=%s&issuer=%s",
                appName, user, secret, appName
        );
    }
}

