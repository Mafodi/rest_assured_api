import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;

import java.io.File;

import static io.restassured.RestAssured.*;


public class BugTest {

    public static void main(String[] args) {

        RestAssured.baseURI = "https://mafodi-padi.atlassian.net/";

        String createIssueResponse = given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic bWRwYWRpQGdtYWlsLmNvbTpBVEFUVDN4RmZHRjA0bldQTFM0dW9GQ0Rab3NfMGo3aVFSVFQyWE1YMmpGNDNNNVMwRUUxSE9ZeWdnYnVJZEtfcEdYb1hjeV9EVC1UQ3FFdWVXbHduWkpPdmdGd2I3MWc1cHFrU0lvWk52VnhaWmpGemhBRFQ5M3BVRHJvSGplQTloamxldVQ4QnYtVEZKSmxUQXZaS2M4S0NmcW5lWU5meW5DN1hjRnlUMDBMZmdFY2k3QVNLTmc9RDA3OEY0QTE=")
                .body("{\n" +
                        "    \"fields\": {\n" +
                        "       \"project\":\n" +
                        "       {\n" +
                        "          \"key\": \"SCRUM\"\n" +
                        "       },\n" +
                        "       \"summary\": \"Toggles items are not working - automation rest assured\",\n" +
                        "       \"issuetype\": {\n" +
                        "          \"name\": \"Bug\"\n" +
                        "       }\n" +
                        "   }\n" +
                        "}\n")
                .log().all()
                .post("rest/api/3/issue")
                .then()
                    .log().all()
                    .assertThat().statusCode(201)
                    .extract().response().asString();

        JsonPath js = new JsonPath(createIssueResponse);
        String issueId = js.getString("id");
        System.out.println(issueId);

        //add attachment
        given()
                .pathParams("key", issueId)
                .header("X-Atlassian-Token", "no-check")
                .header("Authorization", "Basic bWRwYWRpQGdtYWlsLmNvbTpBVEFUVDN4RmZHRjA0bldQTFM0dW9GQ0Rab3NfMGo3aVFSVFQyWE1YMmpGNDNNNVMwRUUxSE9ZeWdnYnVJZEtfcEdYb1hjeV9EVC1UQ3FFdWVXbHduWkpPdmdGd2I3MWc1cHFrU0lvWk52VnhaWmpGemhBRFQ5M3BVRHJvSGplQTloamxldVQ4QnYtVEZKSmxUQXZaS2M4S0NmcW5lWU5meW5DN1hjRnlUMDBMZmdFY2k3QVNLTmc9RDA3OEY0QTE=")
                .multiPart("file", new File("/Users/dede/Documents/upskill-repositories/api/files/Screenshot 2025-09-11 at 15.59.47.png")).log().all()
                .post("rest/api/3/issue/{key}/attachments")
                .then()
                    .log().all()
                    .assertThat().statusCode(200);


        // get issue
        String getIssureResponse = given()
                .pathParams("key", issueId)
                .header("Authorization", "Basic bWRwYWRpQGdtYWlsLmNvbTpBVEFUVDN4RmZHRjA0bldQTFM0dW9GQ0Rab3NfMGo3aVFSVFQyWE1YMmpGNDNNNVMwRUUxSE9ZeWdnYnVJZEtfcEdYb1hjeV9EVC1UQ3FFdWVXbHduWkpPdmdGd2I3MWc1cHFrU0lvWk52VnhaWmpGemhBRFQ5M3BVRHJvSGplQTloamxldVQ4QnYtVEZKSmxUQXZaS2M4S0NmcW5lWU5meW5DN1hjRnlUMDBMZmdFY2k3QVNLTmc9RDA3OEY0QTE=")
                .when()
                    .get("rest/api/3/issue/{key}")
                .then()
                    .log().all()
                .assertThat().statusCode(200)
                .extract().response().asString();

        JsonPath js1 = new JsonPath(getIssureResponse);
        String issueStatusCategoryChangeDate = js1.getString("fields.statuscategorychangedate");
        System.out.println(issueStatusCategoryChangeDate);



    }

}
