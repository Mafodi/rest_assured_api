import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import pojo.LoginRequest;
import pojo.LoginResponse;
import pojo.OrderDetail;
import pojo.Orders;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

public class ECommerceAPITest {

    public static void main(String[] args) {

        // 1. Login
       RequestSpecification req = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com").setContentType(ContentType.JSON).build();

       LoginRequest loginRequest = new LoginRequest();
       loginRequest.setUserEmail("mdpadi@gmail.com");
       loginRequest.setUserPassword("D@v!d821");
       RequestSpecification reqLogin = given().log().all().spec(req).body(loginRequest);

       LoginResponse loginResponse = reqLogin.when().post("/api/ecom/auth/login")
               .then().log().all().extract().response().as(LoginResponse.class);

       String token = loginResponse.getToken();
       String userId = loginResponse.getUserId();
       String message = loginResponse.getMessage();

       System.out.println("token: " + token);
       System.out.println("userId: " + userId);
       System.out.println("message: " + message);

       // 2. Add Product
       RequestSpecification reqCreateProductBaseUrl = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com").addHeader("Authorization", token).build();

        RequestSpecification reqAddProduct = given().log().all().spec(reqCreateProductBaseUrl)
                .param("productName", "Macbook Air M1")
                .param("productAddedBy", userId)
                .param("productCategory", "Electronics")
                .param("productSubCategory", "Laptops")
                .param("productPrice", "2999")
                .param("productDescription", "Apple Macbook Air M1 2020 Laptop")
                .param("productFor", "All")
                .multiPart("productImage", new File("/Users/dede/Documents/upskill-repositories/api/files/IMG_4498.jpg"));

        String createProductResponse = reqAddProduct.when().post("/api/ecom/product/add-product")
                .then().log().all().extract().response().asString();

        JsonPath js = new JsonPath(createProductResponse);
        String productId = js.getString("productId");

        // 3. Create Order
        RequestSpecification createOrderBaseReq = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com/").setContentType(ContentType.JSON)
                .addHeader("Authorization", token).build();

        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setCountry("South Africa");
        orderDetail.setProductOrderedId(productId);

        List<OrderDetail> orderDetailList = new ArrayList<>();
        orderDetailList.add(orderDetail);


        Orders orders = new Orders();
        orders.setOrders(orderDetailList);

        RequestSpecification createOrderReq = given().log().all().spec(createOrderBaseReq).body(orders);

        String responseAddOrder = createOrderReq.when().post("/api/ecom/order/create-order").then().log().all().extract().response().asString();
        System.out.println("Order response: " + responseAddOrder);

        // 4. Delete Product
        RequestSpecification deleteProductBaseReq = new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com/")
                .addHeader("Authorization", token)
                .setContentType(ContentType.JSON)
                .build();

        RequestSpecification deleteProdReq = given().log().all().spec(deleteProductBaseReq).pathParam("productId", productId);

        String deleteProductResponse = deleteProdReq.when().delete("/api/ecom/product/delete-product/{productId}")
                .then().log().all().extract().response().asString();

        JsonPath js1 = new JsonPath(deleteProductResponse);
        Assert.assertEquals(js1.get("message"),"Product Deleted Successfully");



    }

}
