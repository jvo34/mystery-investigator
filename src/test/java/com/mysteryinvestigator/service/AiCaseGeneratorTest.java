package com.mysteryinvestigator.service;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Difficulty;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.PushPromiseHandler;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiCaseGeneratorTest {

    @Test
    void retriesWhenFirstPayloadIsInvalidAndSecondPayloadIsValid() {
        SequentialHttpClient httpClient = new SequentialHttpClient(List.of(
                new ResponseSpec(200, wrapModelContent("{}")),
                new ResponseSpec(200, wrapModelContent(validCasePayload()))
        ));

        AiCaseGenerator generator = new AiCaseGenerator(
                httpClient,
                "test-key",
                "https://example.test/v1/chat/completions",
                "test-model"
        );

        CaseFile caseFile = generator.generateCase(Difficulty.EASY);

        assertNotNull(caseFile);
        assertEquals(2, httpClient.getSendCalls());
        assertTrue(caseFile.getSuspects().size() >= 3);
        assertTrue(caseFile.findSuspectById(caseFile.getTrueCulpritId()).isPresent());
    }

    @Test
    void throwsAfterRetryWhenBothPayloadsAreInvalid() {
        SequentialHttpClient httpClient = new SequentialHttpClient(List.of(
                new ResponseSpec(200, wrapModelContent("{}")),
                new ResponseSpec(200, wrapModelContent("{\"caseTitle\":\"still invalid\"}"))
        ));

        AiCaseGenerator generator = new AiCaseGenerator(
                httpClient,
                "test-key",
                "https://example.test/v1/chat/completions",
                "test-model"
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> generator.generateCase(Difficulty.EASY)
        );

        assertTrue(exception.getMessage().contains("after retry"));
        assertEquals(2, httpClient.getSendCalls());
    }

    private static String wrapModelContent(String modelContent) {
        String escaped = modelContent
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");

        return "{\"choices\":[{\"message\":{\"content\":\"" + escaped + "\"}}]}";
    }

    private static String validCasePayload() {
        return """
                {
                  "caseTitle": "The Clocktower Alibi",
                  "victim": "Marin Cole",
                  "crimeType": "THEFT",
                  "crimeLocation": "Old Clocktower Museum",
                  "trueCulpritId": "S2",
                  "suspects": [
                    {
                      "id": "S1",
                      "name": "Iris Bell",
                      "occupation": "Archivist",
                      "relationshipToVictim": "Colleague",
                      "motive": "She wanted recognition",
                      "alibi": "Cataloging documents",
                      "personality": "Nervous",
                      "secret": "Faked one report",
                      "generalStatement": "I stayed in the archive room.",
                      "suspiciousBehavior": "Avoids timeline questions",
                      "culpritLie": "",
                      "motiveStrength": 6,
                      "opportunityLevel": 5,
                      "isCulprit": false
                    },
                    {
                      "id": "S2",
                      "name": "Dorian Pike",
                      "occupation": "Collector",
                      "relationshipToVictim": "Buyer",
                      "motive": "Needed leverage in a debt negotiation",
                      "alibi": "At a private dinner by 9:00 PM",
                      "personality": "Composed",
                      "secret": "Linked to shadow auction accounts",
                      "generalStatement": "I had already left the tower.",
                      "suspiciousBehavior": "Deflects with legal threats",
                      "culpritLie": "I left before the theft window.",
                      "motiveStrength": 9,
                      "opportunityLevel": 9,
                      "isCulprit": true
                    },
                    {
                      "id": "S3",
                      "name": "Nell Rowan",
                      "occupation": "Security Lead",
                      "relationshipToVictim": "Facility staff",
                      "motive": "Feared dismissal",
                      "alibi": "Monitoring side entrance",
                      "personality": "Blunt",
                      "secret": "Ignored prior alarm faults",
                      "generalStatement": "I followed the patrol route.",
                      "suspiciousBehavior": "Overexplains procedure",
                      "culpritLie": "",
                      "motiveStrength": 5,
                      "opportunityLevel": 6,
                      "isCulprit": false
                    }
                  ],
                  "clues": [
                    {
                      "id": "C1",
                      "name": "Broken Display Seal",
                      "description": "Seal fragment from the breached case",
                      "locationFound": "Main Gallery",
                      "relatedSuspectId": "S2",
                      "importanceLevel": "HIGH",
                      "isRedHerring": false,
                      "unlockCondition": null
                    },
                    {
                      "id": "C2",
                      "name": "Disabled Camera Log",
                      "description": "Camera feed was paused for four minutes",
                      "locationFound": "Control Booth",
                      "relatedSuspectId": "S3",
                      "importanceLevel": "MEDIUM",
                      "isRedHerring": true,
                      "unlockCondition": null
                    },
                    {
                      "id": "C3",
                      "name": "Auction Memo",
                      "description": "Memo links artifact to private sale",
                      "locationFound": "Victim Office",
                      "relatedSuspectId": "S2",
                      "importanceLevel": "CRITICAL",
                      "isRedHerring": false,
                      "unlockCondition": null
                    },
                    {
                      "id": "C4",
                      "name": "Mud Transfer",
                      "description": "Muddy dust near service ladder",
                      "locationFound": "Service Stair",
                      "relatedSuspectId": "S1",
                      "importanceLevel": "LOW",
                      "isRedHerring": true,
                      "unlockCondition": null
                    },
                    {
                      "id": "C5",
                      "name": "Valet Ticket",
                      "description": "Ticket time contradicts suspect alibi",
                      "locationFound": "Main Gallery",
                      "relatedSuspectId": "S2",
                      "importanceLevel": "CRITICAL",
                      "isRedHerring": false,
                      "unlockCondition": null
                    },
                    {
                      "id": "C6",
                      "name": "Glove Fiber",
                      "description": "Fiber trace from expensive driving gloves",
                      "locationFound": "Victim Office",
                      "relatedSuspectId": "S2",
                      "importanceLevel": "HIGH",
                      "isRedHerring": false,
                      "unlockCondition": null
                    }
                  ],
                  "locations": [
                    {
                      "name": "Main Gallery",
                      "description": "Primary exhibit hall",
                      "clueIds": ["C1", "C5"]
                    },
                    {
                      "name": "Control Booth",
                      "description": "Security operations room",
                      "clueIds": ["C2"]
                    },
                    {
                      "name": "Victim Office",
                      "description": "Private office overlooking exhibits",
                      "clueIds": ["C3", "C6"]
                    }
                  ],
                  "timeline": [
                    {
                      "time": "20:50",
                      "description": "Gallery closes and staff begin shutdown",
                      "relatedSuspectId": "S3"
                    },
                    {
                      "time": "21:10",
                      "description": "Suspect claims to leave for dinner",
                      "relatedSuspectId": "S2"
                    },
                    {
                      "time": "21:34",
                      "description": "Artifact confirmed missing",
                      "relatedSuspectId": null
                    }
                  ]
                }
                """;
    }

    private record ResponseSpec(int statusCode, String body) {
    }

    private static final class SequentialHttpClient extends HttpClient {
        private final Deque<ResponseSpec> responses;
        private int sendCalls;

        private SequentialHttpClient(List<ResponseSpec> responses) {
            this.responses = new ArrayDeque<>(responses);
            this.sendCalls = 0;
        }

        @Override
        public Optional<CookieHandler> cookieHandler() {
            return Optional.empty();
        }

        @Override
        public Optional<Duration> connectTimeout() {
            return Optional.of(Duration.ofSeconds(1));
        }

        @Override
        public Redirect followRedirects() {
            return Redirect.NEVER;
        }

        @Override
        public Optional<ProxySelector> proxy() {
            return Optional.empty();
        }

        @Override
        public SSLContext sslContext() {
            try {
                return SSLContext.getDefault();
            } catch (NoSuchAlgorithmException ex) {
                throw new IllegalStateException(ex);
            }
        }

        @Override
        public SSLParameters sslParameters() {
            return new SSLParameters();
        }

        @Override
        public Optional<Authenticator> authenticator() {
            return Optional.empty();
        }

        @Override
        public Version version() {
            return Version.HTTP_1_1;
        }

        @Override
        public Optional<Executor> executor() {
            return Optional.empty();
        }

        @Override
        public <T> HttpResponse<T> send(HttpRequest request, BodyHandler<T> responseBodyHandler) throws IOException {
            ResponseSpec responseSpec = responses.pollFirst();
            if (responseSpec == null) {
                throw new IOException("No fake response available.");
            }

            sendCalls++;
            @SuppressWarnings("unchecked")
            HttpResponse<T> response = (HttpResponse<T>) new StaticHttpResponse(
                    request,
                    responseSpec.statusCode(),
                    responseSpec.body()
            );
            return response;
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(
                HttpRequest request,
                BodyHandler<T> responseBodyHandler
        ) {
            return CompletableFuture.failedFuture(new UnsupportedOperationException("Not used in tests"));
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(
                HttpRequest request,
                BodyHandler<T> responseBodyHandler,
                PushPromiseHandler<T> pushPromiseHandler
        ) {
            return CompletableFuture.failedFuture(new UnsupportedOperationException("Not used in tests"));
        }

        private int getSendCalls() {
            return sendCalls;
        }
    }

    private static final class StaticHttpResponse implements HttpResponse<String> {
        private final HttpRequest request;
        private final int statusCode;
        private final String body;

        private StaticHttpResponse(HttpRequest request, int statusCode, String body) {
            this.request = request;
            this.statusCode = statusCode;
            this.body = body;
        }

        @Override
        public int statusCode() {
            return statusCode;
        }

        @Override
        public HttpRequest request() {
            return request;
        }

        @Override
        public Optional<HttpResponse<String>> previousResponse() {
            return Optional.empty();
        }

        @Override
        public HttpHeaders headers() {
            return HttpHeaders.of(Map.of(), (key, value) -> true);
        }

        @Override
        public String body() {
            return body;
        }

        @Override
        public Optional<javax.net.ssl.SSLSession> sslSession() {
            return Optional.empty();
        }

        @Override
        public URI uri() {
            return request.uri();
        }

        @Override
        public HttpClient.Version version() {
          return HttpClient.Version.HTTP_1_1;
        }
    }
}
