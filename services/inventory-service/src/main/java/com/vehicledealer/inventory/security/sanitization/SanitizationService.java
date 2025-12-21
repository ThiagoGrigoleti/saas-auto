package com.vehicledealer.inventory.security.sanitization;

import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;
import org.springframework.stereotype.Service;

@Service
public class SanitizationService {

    // Allow common block elements and strict formatting but NO SCRIPTS
    private final PolicyFactory policy = Sanitizers.FORMATTING.and(Sanitizers.BLOCKS).and(Sanitizers.LINKS);

    public String sanitize(String input) {
        if (input == null) {
            return null;
        }
        return policy.sanitize(input);
    }

    public String sanitizeStrict(String input) {
        if (input == null) {
            return null;
        }
        // Removes ALL HTML tags
        return input.replaceAll("<[^>]*>", "");
    }
}
