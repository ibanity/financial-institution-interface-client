package org.isabel.apis.fiinterface.http.requestbody;

import org.isabel.apis.fiinterface.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class URLEncodedRequestBodyCreatorTest {

    private URLEncodedRequestBodyCreator creator;

    @BeforeEach
    void setUp() {
        creator = new URLEncodedRequestBodyCreator();
    }

    static class SimpleTestObject {
        private String stringField;
        private int intField;

        public SimpleTestObject(String stringField, int intField) {
            this.stringField = stringField;
            this.intField = intField;
        }
    }

    static class SingleFieldTestObject {
        private String singleField;

        public SingleFieldTestObject(String singleField) {
            this.singleField = singleField;
        }
    }

    static class EmptyTestObject {
        // No fields
    }

    // Test classes for various scenarios

    static class MultiFieldTestObject {
        private String field1;
        private String field2;
        private int intValue;
        private long longValue;
        private boolean booleanValue;
        private double doubleValue;

        public MultiFieldTestObject(
                String field1, String field2, int intValue,
                long longValue, boolean booleanValue, double doubleValue
        ) {
            this.field1 = field1;
            this.field2 = field2;
            this.intValue = intValue;
            this.longValue = longValue;
            this.booleanValue = booleanValue;
            this.doubleValue = doubleValue;
        }
    }

    static class BooleanTestObject {
        private boolean booleanField;

        public BooleanTestObject(boolean booleanField) {
            this.booleanField = booleanField;
        }
    }

    static class NumericTestObject {
        private int intValue;
        private long longValue;
        private double doubleValue;
        private float floatValue;

        public NumericTestObject(int intValue, long longValue, double doubleValue, float floatValue) {
            this.intValue = intValue;
            this.longValue = longValue;
            this.doubleValue = doubleValue;
            this.floatValue = floatValue;
        }
    }

    static class PrivateFieldTestObject {
        private String privateString;
        private int privateInt;

        public PrivateFieldTestObject(String privateString, int privateInt) {
            this.privateString = privateString;
            this.privateInt = privateInt;
        }
    }

    static class PublicFieldTestObject {
        public String publicString;
        public int publicInt;
    }

    static class ProtectedFieldTestObject {
        protected String protectedField;

        public ProtectedFieldTestObject(String protectedField) {
            this.protectedField = protectedField;
        }
    }

    static class PackagePrivateFieldTestObject {
        String packageField;
    }

    static class ComplexTestObject {
        private String grantType;
        private String scope;
        private String clientId;
        private String clientSecret;
        private boolean active;
        private int expiresIn;
        private long timestamp;

        public ComplexTestObject(
                String grantType, String scope, String clientId,
                String clientSecret, boolean active, int expiresIn, long timestamp
        ) {
            this.grantType = grantType;
            this.scope = scope;
            this.clientId = clientId;
            this.clientSecret = clientSecret;
            this.active = active;
            this.expiresIn = expiresIn;
            this.timestamp = timestamp;
        }
    }

    static class ParentTestObject {
        protected String parentField;

        public ParentTestObject(String parentField) {
            this.parentField = parentField;
        }
    }

    static class ChildTestObject extends ParentTestObject {
        private String childField;
        private int childInt;

        public ChildTestObject(String childField, int childInt, String parentField) {
            super(parentField);
            this.childField = childField;
            this.childInt = childInt;
        }
    }

    @Nested
    @DisplayName("Media Type Tests")
    class MediaTypeTests {

        @Test
        @DisplayName("Should return URL_ENCODED media type")
        void shouldReturnUrlEncodedMediaType() {
            MediaType mediaType = creator.getMediaType();

            assertEquals(MediaType.URL_ENCODED, mediaType);
            assertEquals("application/x-www-form-urlencoded", mediaType.mime());
        }
    }

    @Nested
    @DisplayName("Request Body Creation Tests")
    class RequestBodyCreationTests {

        @Test
        @DisplayName("Should create URL encoded body from simple object")
        void shouldCreateUrlEncodedBodyFromSimpleObject() {
            SimpleTestObject testObject = new SimpleTestObject("testValue", 42);

            String result = creator.createBody(testObject);

            assertEquals("stringField=testValue&intField=42", result);
        }

        @Test
        @DisplayName("Should create URL encoded body with multiple fields")
        void shouldCreateUrlEncodedBodyWithMultipleFields() {
            MultiFieldTestObject testObject = new MultiFieldTestObject(
                    "value1", "value2", 123, 456L, true, 3.14
            );

            String result = creator.createBody(testObject);

            assertEquals("field1=value1&field2=value2&intValue=123&longValue=456&booleanValue=true&doubleValue=3.14",
                         result);
        }

        @Test
        @DisplayName("Should handle object with single field")
        void shouldHandleObjectWithSingleField() {
            SingleFieldTestObject testObject = new SingleFieldTestObject("singleValue");

            String result = creator.createBody(testObject);

            assertEquals("singleField=singleValue", result);
        }

        @Test
        @DisplayName("Should handle object with null field values")
        void shouldHandleObjectWithNullFieldValues() {
            SimpleTestObject testObject = new SimpleTestObject(null, 42);

            String result = creator.createBody(testObject);

            assertEquals("stringField=null&intField=42", result);
        }

        @Test
        @DisplayName("Should handle object with empty string values")
        void shouldHandleObjectWithEmptyStringValues() {
            SimpleTestObject testObject = new SimpleTestObject("", 0);

            String result = creator.createBody(testObject);

            assertEquals("stringField=&intField=0", result);
        }

        @Test
        @DisplayName("Should handle object with no fields")
        void shouldHandleObjectWithNoFields() {
            EmptyTestObject testObject = new EmptyTestObject();

            String result = creator.createBody(testObject);

            assertEquals("", result);
        }

        @Test
        @DisplayName("Should handle object with special characters in field values")
        void shouldHandleObjectWithSpecialCharactersInFieldValues() {
            SimpleTestObject testObject = new SimpleTestObject("value with spaces & symbols!", 999);

            String result = creator.createBody(testObject);

            assertEquals("stringField=value with spaces & symbols!&intField=999", result);
        }

        @Test
        @DisplayName("Should handle object with boolean false value")
        void shouldHandleObjectWithBooleanFalseValue() {
            BooleanTestObject testObject = new BooleanTestObject(false);

            String result = creator.createBody(testObject);

            assertEquals("booleanField=false", result);
        }

        @Test
        @DisplayName("Should handle object with boolean true value")
        void shouldHandleObjectWithBooleanTrueValue() {
            BooleanTestObject testObject = new BooleanTestObject(true);

            String result = creator.createBody(testObject);

            assertEquals("booleanField=true", result);
        }

        @Test
        @DisplayName("Should handle object with numeric zero values")
        void shouldHandleObjectWithNumericZeroValues() {
            NumericTestObject testObject = new NumericTestObject(0, 0L, 0.0, 0.0f);

            String result = creator.createBody(testObject);

            assertEquals("intValue=0&longValue=0&doubleValue=0.0&floatValue=0.0", result);
        }

        @Test
        @DisplayName("Should handle object with negative numeric values")
        void shouldHandleObjectWithNegativeNumericValues() {
            NumericTestObject testObject = new NumericTestObject(-1, -100L, -3.14, -2.5f);

            String result = creator.createBody(testObject);

            assertEquals("intValue=-1&longValue=-100&doubleValue=-3.14&floatValue=-2.5", result);
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should create valid URL encoded string for complex object")
        void shouldCreateValidUrlEncodedStringForComplexObject() {
            ComplexTestObject testObject = new ComplexTestObject(
                    "client_credentials",
                    "read write",
                    "testClientId",
                    "testClientSecret",
                    true,
                    3600,
                    12345
            );

            String result = creator.createBody(testObject);

            assertEquals("grantType=client_credentials&scope=read " +
                                 "write&clientId=testClientId&clientSecret=testClientSecret&active=true&expiresIn" +
                                 "=3600&timestamp=12345", result);
        }

        @Test
        @DisplayName("Should maintain field order consistency")
        void shouldMaintainFieldOrderConsistency() {
            SimpleTestObject testObject = new SimpleTestObject("test", 42);

            String result1 = creator.createBody(testObject);
            String result2 = creator.createBody(testObject);

            assertEquals(result1, result2);
        }

        @Test
        @DisplayName("Should handle inheritance correctly")
        void shouldHandleInheritanceCorrectly() {
            ChildTestObject testObject = new ChildTestObject("childValue", 42, "parentValue");

            String result = creator.createBody(testObject);

            assertEquals("childField=childValue&childInt=42", result);
        }
    }
}
