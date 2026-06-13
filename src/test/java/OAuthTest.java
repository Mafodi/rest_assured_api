import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.testng.Assert;
import pojo.Api;
import pojo.GetCourse;
import pojo.WebAutomation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.*;

public class OAuthTest {

    public static void main(String[] args) {

        String[] courseTitles = {"Selenium Webdriver Java", "Cypress", "Protractor"};

        String response = given()
                .formParam("client_id", "692183103107-p0m7ent2hk7suguv4vq22hjcfhcr43pj.apps.googleusercontent.com")
                .formParam("client_secret", "erZOWM9g3UtwNRj340YYaK_W")
                .formParam("grant_type", "client_credentials")
                .formParam("scope", "trust")
                .when().log().all()
                .post("https://rahulshettyacademy.com/oauthapi/oauth2/resourceOwner/token").asString();

        System.out.println(response);
        JsonPath jsonPath = new JsonPath(response);
        String accessToken = jsonPath.getString("access_token");

        GetCourse gc = given()
                .queryParam("access_token", accessToken)
                .when().log().all()
                    .get("https://rahulshettyacademy.com/oauthapi/getCourseDetails").as(GetCourse.class);

        System.out.println(gc.getLinkedIn());
        System.out.println(gc.getInstructor());
        // print soapui api course title
        System.out.println(gc.getCourses().getApi().get(1).getCourseTitle());

        List<Api> apiCourses = gc.getCourses().getApi();
        for(int i=0; i < apiCourses.size(); i++) {
            if(apiCourses.get(i).getCourseTitle().equalsIgnoreCase("SoapUI Webservices Testing")) {
                System.out.println(apiCourses.get(i).getPrice());
            }
        }


        for(int i=0;i < apiCourses.size();i++) {
            int sum = 0;
            sum = sum + Integer.parseInt(apiCourses.get(i).getPrice());
        }

        // Get course titles of WebAutomation
        ArrayList<String> a = new ArrayList<>();
        List<WebAutomation> webAutomationCourses = gc.getCourses().getWebAutomation();
        System.out.println("Web Automation Course Titles:");
        for(int i=0; i < webAutomationCourses.size(); i++) {
            // add course title to array list
            a.add(webAutomationCourses.get(i).getCourseTitle());
        }

        // convert courseTitles array to list for easy comparison
        List<String> expectedList = Arrays.asList(courseTitles);
        Assert.assertTrue(a.equals(expectedList));


    }

}
