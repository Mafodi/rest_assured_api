import files.Payload;
import files.ReUsableMethods;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;

public class DynamicJson {

    @Test(dataProvider="BooksData")
    public void addBook(String isbn, String aisle) {

        RestAssured.baseURI = "http://216.10.245.166";

        String response = given()
                    .log().all().header("Content-Type", "application/json")
                    .body(Payload.addBook(isbn, aisle))
                .when()
                    .post("Library/Addbook.php")
                .then()
                    .log().all()
                    .assertThat().statusCode(200)
                    .extract().response().asString();

        JsonPath addJs = ReUsableMethods.rawToJson(response);
        String id = addJs.get("ID");
        System.out.println(id);

        // delete book
        /*String deleteResponse = given()
                .body(Payload.deleteBook(id))
        .when()
                .post("Library/DeleteBook.php")
                .then()
                    .log().all()
                    .assertThat().statusCode(200)
                    .extract().response().asString();

        JsonPath deleteJs = ReUsableMethods.rawToJson(deleteResponse);
        String deletedMsg = deleteJs.getString("msg");
        Assert.assertEquals(deletedMsg, "book is successfully deleted");

        // get book
        String getResponse = given()
                .queryParam("ID", id)
                .when()
                    .get("Library/GetBook.php?ID=" + id)
                .then()
                    .log().all().assertThat().statusCode(404)
                    .extract().response().asString();

        JsonPath js = ReUsableMethods.rawToJson(getResponse);
        String getBookMsg = js.get("msg");
        Assert.assertEquals(getBookMsg, "The book by requested bookid / author name does not exists!");*/

    }

    // create delete method and pass data

    @DataProvider(name="BooksData")
    public Object[][] getData() {
        return new Object[][] {{"443", "sbpc"}, {"444", "bbpc"}, {"445", "jjpn"}};
    }

}
