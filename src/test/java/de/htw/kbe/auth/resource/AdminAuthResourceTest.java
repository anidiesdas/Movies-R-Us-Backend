package de.htw.kbe.auth.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.TestAccounts;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
class AdminAuthResourceTest {

    private static final String LOGIN = "/api/admin/auth/login";
    private static final String MILESTONES = "/api/admin/milestones";
    private static final String EMAIL = "email";
    private static final String PASSWORD = "password";

    @Test
    void login_rightCredentials_returnsAdminToken() {
        given().contentType(ContentType.JSON)
                .body(Map.of(EMAIL, " Admin@Example.org ", PASSWORD, AdminAccount.PASSWORD))
                .when().post(LOGIN)
                .then().statusCode(200)
                .body("accessToken", notNullValue())
                .body("accessTokenExpiresAt", notNullValue());
    }

    @Test
    void login_wrongPassword_returnsUnauthorizedWithTheUsualMessage() {
        given().contentType(ContentType.JSON)
                .body(Map.of(EMAIL, AdminAccount.EMAIL, PASSWORD, TestAccounts.PASSWORD))
                .when().post(LOGIN)
                .then().statusCode(401)
                .body("message", equalTo("E-Mail oder Passwort falsch."));
    }

    @Test
    void login_missingPassword_returnsBadRequest() {
        given().contentType(ContentType.JSON).body(Map.of(EMAIL, AdminAccount.EMAIL))
                .when().post(LOGIN)
                .then().statusCode(400);
    }

    @Test
    void adminEndpoint_withUserToken_isForbidden() {
        given().auth().oauth2(TestAccounts.accessToken()).when().get(MILESTONES).then().statusCode(403);
    }

    @Test
    void adminEndpoint_withoutToken_isUnauthorized() {
        given().when().get(MILESTONES).then().statusCode(401);
    }

    @Test
    void userEndpoint_withAdminToken_isUnauthorized() {
        given().auth().oauth2(AdminAccount.accessToken()).when().get("/api/me").then().statusCode(401);
    }
}
