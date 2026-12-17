package com.ai.deskai.features.command.ticket;

import com.ai.deskai.adapters.in.web.dto.ticket.CreateTicketRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class RequestHashGenerator {
    public static String generateHash(CreateTicketCommand request){
        String content = request.description() + "\n" + request.title();

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    content.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não está disponível", e);
        }
    }
}
