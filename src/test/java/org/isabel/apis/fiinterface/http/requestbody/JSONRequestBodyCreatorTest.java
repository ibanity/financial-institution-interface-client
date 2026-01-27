package org.isabel.apis.fiinterface.http.requestbody;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.isabel.apis.fiinterface.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the JSONRequestBodyCreator class.
 *
 * @author Kevin Strijbos
 */
@DisplayName("JSONRequestBodyCreator Tests")
class JSONRequestBodyCreatorTest {

    private JSONRequestBodyCreator jsonRequestBodyCreator;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        jsonRequestBodyCreator = new JSONRequestBodyCreator(objectMapper);
    }

    @Test
    @DisplayName("getMediaType should return JSON media type")
    void getMediaType_ShouldReturnJSONMediaType() {
        // When
        MediaType result = jsonRequestBodyCreator.getMediaType();

        // Then
        assertEquals(MediaType.JSON_API, result);
    }

    @Test
    @DisplayName("createBody should return JSON string for simple string")
    void createBody_WithSimpleString_ShouldReturnJSONString() {
        // Given
        String testObject = "test";

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("\"test\"", result);
    }

    @Test
    @DisplayName("createBody should return JSON string for integer")
    void createBody_WithInteger_ShouldReturnJSONString() {
        // Given
        Integer testObject = 42;

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("42", result);
    }

    @Test
    @DisplayName("createBody should return JSON string for boolean")
    void createBody_WithBoolean_ShouldReturnJSONString() {
        // Given
        Boolean testObject = true;

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("true", result);
    }

    @Test
    @DisplayName("createBody should return JSON string for simple map")
    void createBody_WithSimpleMap_ShouldReturnJSONString() {
        // Given
        Map<String, String> testObject = Map.of("key", "value");

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("{\"key\":\"value\"}", result);
    }

    @Test
    @DisplayName("createBody should return JSON string for complex object")
    void createBody_WithComplexObject_ShouldReturnJSONString() {
        // Given
        Map<String, Object> testObject = Map.of(
                "name", "John",
                "age", 30,
                "hobbies", List.of("reading", "swimming")
        );

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertTrue(result.contains("\"name\":\"John\""));
        assertTrue(result.contains("\"age\":30"));
        assertTrue(result.contains("\"hobbies\":[\"reading\",\"swimming\"]"));
        assertTrue(result.startsWith("{"));
        assertTrue(result.endsWith("}"));
    }

    @Test
    @DisplayName("createBody should handle null object")
    void createBody_WithNullObject_ShouldReturnNullString() {
        // Given
        Object testObject = null;

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("null", result);
    }

    @Test
    @DisplayName("createBody should handle empty string")
    void createBody_WithEmptyString_ShouldReturnJSONString() {
        // Given
        String testObject = "";

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("\"\"", result);
    }

    @Test
    @DisplayName("createBody should handle empty list")
    void createBody_WithEmptyList_ShouldReturnEmptyJSONArray() {
        // Given
        List<String> testObject = List.of();

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("[]", result);
    }

    @Test
    @DisplayName("createBody should handle empty map")
    void createBody_WithEmptyMap_ShouldReturnEmptyJSONObject() {
        // Given
        Map<String, Object> testObject = Map.of();

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertEquals("{}", result);
    }

    @Test
    @DisplayName("createBody should handle list of objects")
    void createBody_WithListOfObjects_ShouldReturnJSONArray() {
        // Given
        List<Map<String, String>> testObject = List.of(
                Map.of("id", "1", "name", "Alice"),
                Map.of("id", "2", "name", "Bob")
        );

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertTrue(result.startsWith("["));
        assertTrue(result.endsWith("]"));
        assertTrue(result.contains("\"id\":\"1\""));
        assertTrue(result.contains("\"name\":\"Alice\""));
        assertTrue(result.contains("\"id\":\"2\""));
        assertTrue(result.contains("\"name\":\"Bob\""));
    }

    @Test
    @DisplayName("createBody should handle nested objects")
    void createBody_WithNestedObjects_ShouldReturnNestedJSON() {
        // Given
        Map<String, Object> testObject = Map.of(
                "user", Map.of("name", "John", "email", "john@example.com"),
                "settings", Map.of("theme", "dark", "notifications", true)
        );

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertTrue(result.startsWith("{"));
        assertTrue(result.endsWith("}"));
        assertTrue(result.contains("\"user\":"));
        assertTrue(result.contains("\"name\":\"John\""));
        assertTrue(result.contains("\"email\":\"john@example.com\""));
        assertTrue(result.contains("\"settings\":"));
        assertTrue(result.contains("\"theme\":\"dark\""));
        assertTrue(result.contains("\"notifications\":true"));
    }

    @Test
    @DisplayName("createBody should handle special characters in strings")
    void createBody_WithSpecialCharacters_ShouldEscapeCorrectly() {
        // Given
        Map<String, String> testObject = Map.of(
                "quote", "He said \"Hello\"",
                "backslash", "C:\\Users\\test",
                "newline", "Line 1\nLine 2"
        );

        // When
        String result = jsonRequestBodyCreator.createBody(testObject);

        // Then
        assertTrue(result.startsWith("{"));
        assertTrue(result.endsWith("}"));
        assertTrue(result.contains("\"quote\":\"He said \\\"Hello\\\"\""));
        assertTrue(result.contains("\"backslash\":\"C:\\\\Users\\\\test\""));
        assertTrue(result.contains("\"newline\":\"Line 1\\nLine 2\""));
    }

    @Test
    @DisplayName("createBody should handle object that cannot be serialized")
    void createBody_WithNonSerializableObject_ShouldThrowUncheckedIOException() {
        // Given - Create an object that will cause serialization issues
        Object problematicObject = new Object() {
            @SuppressWarnings("unused")
            public Object getSelf() {
                return this; // Circular reference
            }
        };

        // When & Then
        assertThrows(UncheckedIOException.class, () ->
                jsonRequestBodyCreator.createBody(problematicObject));
    }
}
