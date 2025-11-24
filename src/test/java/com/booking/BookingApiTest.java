package com.booking;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BookingApiTest {
    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "http://localhost:8080/api";
    }

    @Test
    void createBooking_success() {
        String body = """
            {
              "propertyId": 1,
              "guestName": "John Doe",
              "startDate": "2025-01-10",
              "endDate": "2025-01-13"
            }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/bookings")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("guestName", equalTo("John Doe"));
    }

    @Test
    void updateBooking_success() {
        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                      "propertyId": 1,
                      "guestName": "Alex",
                      "startDate": "2025-02-01",
                      "endDate": "2025-02-03"
                    }
                """)
                        .post("/bookings")
                        .then()
                        .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                  "guestName": "Alex Updated",
                  "startDate": "2025-02-02",
                  "endDate": "2025-02-04"
                }
            """)
                .when()
                .put("/bookings/" + bookingId)
                .then()
                .statusCode(200)
                .body("guestName", equalTo("Alex Updated"));
    }

    @Test
    void cancelBooking_success() {
        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                      "propertyId": 1,
                      "guestName": "Guest",
                      "startDate": "2025-03-10",
                      "endDate": "2025-03-12"
                    }
                """)
                        .post("/bookings")
                        .then()
                        .extract().path("id");

        given()
                .when()
                .post("/bookings/" + bookingId + "/cancel")
                .then()
                .statusCode(200)
                .body("status", equalTo("CANCELED"));
    }

    @Test
    void rebookBooking_success() {
        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                      "propertyId": 1,
                      "guestName": "Guest",
                      "startDate": "2025-04-01",
                      "endDate": "2025-04-05"
                    }
                """)
                        .post("/bookings")
                        .then()
                        .extract().path("id");

        given().post("/bookings/" + bookingId + "/cancel");

        given()
                .when()
                .post("/bookings/" + bookingId + "/rebook")
                .then()
                .statusCode(200)
                .body("status", equalTo("ACTIVE"));
    }

    @Test
    void deleteBooking_success() {
        int bookingId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                      "propertyId": 1,
                      "guestName": "Test",
                      "startDate": "2025-05-10",
                      "endDate": "2025-05-12"
                    }
                """)
                        .post("/bookings")
                        .then()
                        .extract().path("id");

        given()
                .when()
                .delete("/bookings/" + bookingId)
                .then()
                .statusCode(204);
    }

    @Test
    void createBlock_success() {
        String body = """
            {
              "propertyId": 1,
              "startDate": "2025-06-01",
              "endDate": "2025-06-10"
            }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/blocks")
                .then()
                .statusCode(201)
                .body("id", notNullValue());
    }

    @Test
    void preventOverlappingBooking() {
        // Create block
        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                  "propertyId": 1,
                  "startDate": "2025-07-01",
                  "endDate": "2025-07-10"
                }
            """)
                .post("/blocks");

        // Try to create overlapping booking
        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                  "propertyId": 1,
                  "guestName": "Overlap Guy",
                  "startDate": "2025-07-05",
                  "endDate": "2025-07-07"
                }
            """)
                .when()
                .post("/bookings")
                .then()
                .statusCode(409)  // conflict
                .body("message", containsStringIgnoringCase("overlap"));
    }

    @AfterEach
    void cleanup() {
        given()
                .when()
                .delete("/bookings")
                .then()
                .statusCode(204);

        given()
                .when()
                .delete("/blocks")
                .then()
                .statusCode(204);
    }
}
