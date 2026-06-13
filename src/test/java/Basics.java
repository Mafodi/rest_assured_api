import files.Payload;
import files.ReUsableMethods;
import io.restassured.RestAssured;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import io.restassured.path.json.JsonPath;
import org.testng.Assert;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Basics {

    public static void main(String[] args) throws IOException {
        // validate if Add Place API is working as expected

        // given - all input details,
        // when - submit the API - resource, http method
        // then - validate the response

        RestAssured.baseURI = "https://rahulshettyacademy.com";
        String response = given().log().all().queryParam("key", "qaclick123").header("Content-type", "application/json")
                .body(new String(Files.readAllBytes(Paths.get("/Users/dede/Documents/upskill-repositories/api/payloads/addPlace.json")))) // create a property file and add path and file name in there
                .when().post("maps/api/place/add/json")
                .then().assertThat().statusCode(200)
                .body("scope", equalTo("APP")).header("Server", "Apache/2.4.52 (Ubuntu)").extract().response().asString();

        System.out.println(response);
        JsonPath js = new JsonPath(response); // for parsing json;
        String placeId = js.getString("place_id");
        System.out.println(placeId);

        // Update Place
        String newAddress = "01 Summer walk, USA";
        given()
                .log().all().queryParam("key", "qaclick123").header("Content-Type", "application/json")
                .body("{\n" +
                        "\"place_id\":\"" + placeId + "\",\n" +
                        "\"address\":\"" + newAddress + "\",\n" +
                        "\"key\":\"qaclick123\"\n" +
                        "}")
                .when()
                    .put("maps/api/place/update/json")
                .then()
                    .assertThat().log().all().statusCode(200).body("msg", equalTo("Address successfully updated"));


        // Get Place
        String getPlaceResponse = given()
                .log().all().queryParam("key", "qaclick123").queryParam("place_id", placeId)
                .when()
                    .get("maps/api/place/get/json")
                .then()
                    .assertThat().log().all().statusCode(200).extract().response().asString();

        JsonPath getPlaceJsonPath = ReUsableMethods.rawToJson(getPlaceResponse);
        String actualAddress = getPlaceJsonPath.getString("address");
        System.out.println("New Address: " + actualAddress);

        Assert.assertEquals(actualAddress, newAddress);


    }
}
