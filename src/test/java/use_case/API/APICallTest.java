package use_case.API;

import entity.Recipe;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLSession;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ApiCallTest {

    private static final String SAMPLE =
            "{ \"results\": [ { "
                    + "\"id\": 123, "
                    + "\"title\": \"Tomato Pasta\", "
                    + "\"image\": \"https://example.com/pasta.jpg\", "
                    + "\"readyInMinutes\": 25, "
                    + "\"diets\": [\"vegan\", \"gluten free\"], "
                    + "\"extendedIngredients\": [{\"name\": \"tomato\"}, {\"name\": \"pasta\"}], "
                    + "\"missedIngredients\": [{\"name\": \"pasta\"}], "
                    + "\"usedIngredients\": [{\"name\": \"tomato\"}], "
                    + "\"analyzedInstructions\": [ {\"steps\": [ "
                    + "{\"step\": \"Boil pasta.\"}, {\"step\": \"Add sauce.\"} ]} ] "
                    + "} ] }";

    // Fake response: the parser only reads body()
    private static class FakeResponse implements HttpResponse<String> {
        private final String body;

        FakeResponse(String body) { this.body = body; }

        @Override public String body() { return body; }
        @Override public int statusCode() { return 200; }
        @Override public HttpRequest request() { return null; }
        @Override public Optional<HttpResponse<String>> previousResponse() { return Optional.empty(); }
        @Override public HttpHeaders headers() { return HttpHeaders.of(Map.of(), (a, b) -> true); }
        @Override public Optional<SSLSession> sslSession() { return Optional.empty(); }
        @Override public URI uri() { return URI.create("https://example.com"); }
        @Override public HttpClient.Version version() { return HttpClient.Version.HTTP_1_1; }
    }

    @Test
    void parsesAllFields() {
        ArrayList<Recipe> recipes = ApiCall.ParseAPICall(new FakeResponse(SAMPLE));

        assertEquals(1, recipes.size());
        Recipe r = recipes.get(0);
        assertEquals(123, r.getId());
        assertEquals("Tomato Pasta", r.getName());
        assertEquals(25, r.getReadyInMinutes());
        assertEquals(2, r.getDiets().size());
        assertEquals(2, r.getIngredients().size());
        assertEquals(1, r.getMissingIngredients().size());
        assertEquals(1, r.getUsedIngredients().size());
        assertEquals(2, r.getInstructions().size());
        assertEquals("Boil pasta.", r.getInstructions().get(0));
    }

    @Test
    void noResultsKeyReturnsEmptyList() {
        assertTrue(ApiCall.ParseAPICall(new FakeResponse("{\"message\": \"error\"}")).isEmpty());
    }

    @Test
    void missingOptionalFieldsGiveEmptyLists() {
        String json = "{\"results\": [{\"id\": 1, \"title\": \"Plain\"}]}";
        Recipe r = ApiCall.ParseAPICall(new FakeResponse(json)).get(0);

        assertTrue(r.getInstructions().isEmpty());
        assertTrue(r.getDiets().isEmpty());
        assertTrue(r.getMissingIngredients().isEmpty());
    }
}