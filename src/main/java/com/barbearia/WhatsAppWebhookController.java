package com.barbearia;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/whatsapp")
public class WhatsAppWebhookController {

    @PostMapping("/webhook")
    public ResponseEntity<Void> receberMensagem(@RequestBody Map<String, Object> payload) {
        String telefone = extrairTelefone(payload);
        String texto = extrairTexto(payload);

        System.out.println("WhatsApp Webhook: Mensagem recebida de " + telefone + " - Texto: " + texto);

        return ResponseEntity.ok().build();
    }

    @SuppressWarnings("unchecked")
    private String extrairTelefone(Map<String, Object> payload) {
        try {
            var entry = ((java.util.List<Map<String, Object>>) payload.get("entry")).get(0);
            var change = ((java.util.List<Map<String, Object>>) entry.get("changes")).get(0);
            var value = (Map<String, Object>) change.get("value");
            var messages = (java.util.List<Map<String, Object>>) value.get("messages");
            return (String) messages.get(0).get("from");
        } catch (Exception e) {
            return "desconhecido";
        }
    }

    @SuppressWarnings("unchecked")
    private String extrairTexto(Map<String, Object> payload) {
        try {
            var entry = ((java.util.List<Map<String, Object>>) payload.get("entry")).get(0);
            var change = ((java.util.List<Map<String, Object>>) entry.get("changes")).get(0);
            var value = (Map<String, Object>) change.get("value");
            var messages = (java.util.List<Map<String, Object>>) value.get("messages");
            var message = messages.get(0);
            var text = (Map<String, Object>) message.get("text");
            return (String) text.get("body");
        } catch (Exception e) {
            return "sem texto";
        }
    }
}
