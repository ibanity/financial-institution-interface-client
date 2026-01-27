package org.isabel.apis.fiinterface.http.requestbody;

import org.isabel.apis.fiinterface.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RequestBodyCreatorFactoryTest {

    @Mock
    private RequestBodyCreator urlEncodedCreator;

    @Mock
    private RequestBodyCreator jsonCreator;

    @Mock
    private RequestBodyCreator xmlCreator;

    private RequestBodyCreatorFactory factory;

    @BeforeEach
    void setUp() {
        when(urlEncodedCreator.getMediaType()).thenReturn(MediaType.URL_ENCODED);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create factory with single request body creator")
        void shouldCreateFactoryWithSingleRequestBodyCreator() {
            List<RequestBodyCreator> creators = List.of(urlEncodedCreator);

            RequestBodyCreatorFactory factory = new RequestBodyCreatorFactory(creators);

            assertNotNull(factory);
        }

        @Test
        @DisplayName("Should create factory with multiple request body creators")
        void shouldCreateFactoryWithMultipleRequestBodyCreators() {
            List<RequestBodyCreator> creators = Arrays.asList(urlEncodedCreator, jsonCreator, xmlCreator);

            RequestBodyCreatorFactory factory = new RequestBodyCreatorFactory(creators);

            assertNotNull(factory);
        }

        @Test
        @DisplayName("Should create factory with empty list of creators")
        void shouldCreateFactoryWithEmptyListOfCreators() {
            List<RequestBodyCreator> creators = Collections.emptyList();

            RequestBodyCreatorFactory factory = new RequestBodyCreatorFactory(creators);

            assertNotNull(factory);
        }
    }

    @Nested
    @DisplayName("Get Request Body Creator Tests")
    class GetRequestBodyCreatorTests {

        @BeforeEach
        void setUp() {
            List<RequestBodyCreator> creators = List.of(urlEncodedCreator);
            factory = new RequestBodyCreatorFactory(creators);
        }

        @Test
        @DisplayName("Should return correct creator for matching media type")
        void shouldReturnCorrectCreatorForMatchingMediaType() {
            RequestBodyCreator result = factory.getRequestBodyCreator(MediaType.URL_ENCODED);

            assertEquals(urlEncodedCreator, result);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for unknown media type")
        void shouldThrowIllegalArgumentExceptionForUnknownMediaType() {
            // Create a mock MediaType that doesn't match any creator
            // Since we only have URL_ENCODED in our test setup, we can't directly test with another MediaType
            // But we can test the scenario where no creator matches

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                              () -> {
                                                                  // Create factory with empty list to simulate no
                                                                  // matching creator
                                                                  RequestBodyCreatorFactory emptyFactory =
                                                                          new RequestBodyCreatorFactory(Collections.emptyList());
                                                                  emptyFactory.getRequestBodyCreator(MediaType.URL_ENCODED);
                                                              });

            assertEquals("Unknown media type: URL_ENCODED", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Multiple Creators Tests")
    class MultipleCreatorsTests {

        @BeforeEach
        void setUp() {
            // Setup different media types for different creators
            when(urlEncodedCreator.getMediaType()).thenReturn(MediaType.URL_ENCODED);

            // Note: Since MediaType is an enum with only URL_ENCODED, 
            // we'll create a test scenario focusing on the existing MediaType
            List<RequestBodyCreator> creators = Arrays.asList(urlEncodedCreator);
            factory = new RequestBodyCreatorFactory(creators);
        }

        @Test
        @DisplayName("Should return first matching creator when multiple creators exist")
        void shouldReturnFirstMatchingCreatorWhenMultipleCreatorsExist() {
            // Create two creators with the same media type to test first match behavior
            RequestBodyCreator anotherUrlEncodedCreator = org.mockito.Mockito.mock(RequestBodyCreator.class);
            when(anotherUrlEncodedCreator.getMediaType()).thenReturn(MediaType.URL_ENCODED);

            List<RequestBodyCreator> creators = Arrays.asList(urlEncodedCreator, anotherUrlEncodedCreator);
            RequestBodyCreatorFactory factoryWithDuplicates = new RequestBodyCreatorFactory(creators);

            RequestBodyCreator result = factoryWithDuplicates.getRequestBodyCreator(MediaType.URL_ENCODED);

            // Should return the first one (urlEncodedCreator)
            assertEquals(urlEncodedCreator, result);
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should work with real RequestBodyCreator implementations")
        void shouldWorkWithRealRequestBodyCreatorImplementations() {
            // Create a real implementation for testing
            RequestBodyCreator realCreator = new RequestBodyCreator() {
                @Override
                public MediaType getMediaType() {
                    return MediaType.URL_ENCODED;
                }

                @Override
                public String createBody(Object requestBody) {
                    return "test=body";
                }
            };

            List<RequestBodyCreator> creators = List.of(realCreator);
            RequestBodyCreatorFactory realFactory = new RequestBodyCreatorFactory(creators);

            RequestBodyCreator result = realFactory.getRequestBodyCreator(MediaType.URL_ENCODED);

            assertEquals(realCreator, result);
            assertEquals(MediaType.URL_ENCODED, result.getMediaType());
            assertEquals("test=body", result.createBody(new Object()));
        }

        @Test
        @DisplayName("Should handle factory lifecycle correctly")
        void shouldHandleFactoryLifecycleCorrectly() {
            // Test that factory can be created, used, and garbage collected properly
            List<RequestBodyCreator> creators = List.of(urlEncodedCreator);
            RequestBodyCreatorFactory lifecycleFactory = new RequestBodyCreatorFactory(creators);

            // Use the factory multiple times
            for (int i = 0; i < 10; i++) {
                RequestBodyCreator result = lifecycleFactory.getRequestBodyCreator(MediaType.URL_ENCODED);
                assertEquals(urlEncodedCreator, result);
            }

            // Factory should still work after repeated use
            RequestBodyCreator finalResult = lifecycleFactory.getRequestBodyCreator(MediaType.URL_ENCODED);
            assertEquals(urlEncodedCreator, finalResult);
        }
    }
}
