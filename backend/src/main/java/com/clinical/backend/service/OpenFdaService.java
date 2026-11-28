package com.clinical.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OpenFdaService {

    private static final Pattern WORD_PATTERN = Pattern.compile("[a-zA-Z]{4,}");
    private final RestClient restClient;

    public OpenFdaService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.fda.gov")
                .build();
    }

    public Optional<String> fetchDrugContext(String userMessage) {
        Matcher matcher = WORD_PATTERN.matcher(userMessage);
        while (matcher.find()) {
            String candidate = matcher.group().toLowerCase();
            Optional<String> result = queryOpenFda(candidate);
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    private Optional<String> queryOpenFda(String drugName) {
        try {
            FdaResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/drug/label.json")
                            .queryParam("search", "openfda.generic_name:" + drugName + "+openfda.brand_name:" + drugName)
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(FdaResponse.class);

            if (response == null || response.results() == null || response.results().isEmpty()) {
                return Optional.empty();
            }

            FdaResult label = response.results().getFirst();
            StringBuilder context = new StringBuilder();
            context.append("Verified OpenFDA Drug Label for ").append(drugName).append(":\n");

            appendSection(context, "Indications", label.indications_and_usage());
            appendSection(context, "Dosage", label.dosage_and_administration());
            appendSection(context, "Warnings", label.warnings());

            return Optional.of(context.toString());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private void appendSection(StringBuilder sb, String title, List<String> section) {
        if (section != null && !section.isEmpty()) {
            String text = section.getFirst();
            if (text.length() > 600) {
                text = text.substring(0, 600) + "...";
            }
            sb.append(title).append(": ").append(text).append("\n");
        }
    }

    private record FdaResponse(List<FdaResult> results) {}

    private record FdaResult(
            List<String> indications_and_usage,
            List<String> dosage_and_administration,
            List<String> warnings
    ) {}
}