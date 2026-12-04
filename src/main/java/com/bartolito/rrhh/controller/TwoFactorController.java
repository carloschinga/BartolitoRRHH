package com.bartolito.rrhh.controller;

import com.bartolito.rrhh.service.RRHHService;
import com.bartolito.rrhh.service.TwoFactorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/2fa")
public class TwoFactorController {

    @Autowired
    private TwoFactorService twoFactorService;

    @Autowired
    private RRHHService rrhhService;

    @PostMapping("/generar")
    public Map<String,String> generar(@RequestBody Map<String,String> req) {

        Integer userId = Integer.parseInt(req.get("usecod"));

        String secret = rrhhService.obtenerSecret(userId);

        if (secret == null) {
            secret = twoFactorService.generarSecret();
            rrhhService.guardar2fa(userId, secret);
        }

        String otpUrl = twoFactorService.generarOtpUrl(
                "Bartolito",
                userId.toString(),
                secret
        );

        return Map.of(
                "secret", secret,
                "otpUrl", otpUrl
        );
    }

    @PostMapping("/validar")
    public Map<String,Object> validar(@RequestBody Map<String,String> req) {

        Integer userId = Integer.parseInt(req.get("usecod"));
        int codigo = Integer.parseInt(req.get("codigo"));

        String secret = rrhhService.obtenerSecret(userId);

        if (secret == null) {
            return Map.of("valido", false, "mensaje", "2FA no configurado");
        }

        boolean ok = twoFactorService.validarCodigo(secret, codigo);

        return Map.of("valido", ok);
    }
}