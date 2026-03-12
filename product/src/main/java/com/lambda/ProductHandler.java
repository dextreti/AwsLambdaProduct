package com.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.util.HashMap;
import java.util.Map;

public class ProductHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final DynamoDbClient ddb = DynamoDbClient.create();
    private static final DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
            .dynamoDbClient(ddb).build();
    private static final DynamoDbTable<Product> productTable = enhancedClient.table("Products", 
            TableSchema.fromBean(Product.class));
    private static final Gson gson = new Gson();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {
        
        context.getLogger().log("Received POST request to /products");
        context.getLogger().log("Request body: " + request.getBody());
        
        try {

            if ("OPTIONS".equals(request.getHttpMethod())) {
                return response(200, "")
                        .withHeaders(getCorsHeaders());
            }          
            
            return createProduct(request, context);
            
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            return response(500, "{\"error\":\"" + e.getMessage() + "\"}")
                    .withHeaders(getCorsHeaders());
        }
    }

    private APIGatewayProxyResponseEvent createProduct(APIGatewayProxyRequestEvent request, Context context) {
        try {
            if (request.getBody() == null || request.getBody().isEmpty()) {
                return response(400, "{\"error\":\"Request body is empty\"}")
                        .withHeaders(getCorsHeaders());
            }
            
            Product product = gson.fromJson(request.getBody(), Product.class);
            
            // Validate required fields
            if (product.getProduct_id() == null || product.getProduct_id().trim().isEmpty()) {
                return response(400, "{\"error\":\"product_id is required\"}")
                        .withHeaders(getCorsHeaders());
            }
            if (product.getProduct_name() == null || product.getProduct_name().trim().isEmpty()) {
                return response(400, "{\"error\":\"product_name is required\"}")
                        .withHeaders(getCorsHeaders());
            }
            
            context.getLogger().log("Saving product: ID=" + product.getProduct_id() + 
                                   ", Name=" + product.getProduct_name());
            
            productTable.putItem(product);
            
            return response(201, gson.toJson(product))
                    .withHeaders(getCorsHeaders());
            
        } catch (JsonSyntaxException e) {
            return response(400, "{\"error\":\"Invalid JSON format: " + e.getMessage() + "\"}")
                    .withHeaders(getCorsHeaders());
        }
    }

    private Map<String, String> getCorsHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Access-Control-Allow-Methods", "POST, OPTIONS");
        headers.put("Access-Control-Allow-Headers", "Content-Type,X-Amz-Date,Authorization,X-Api-Key,X-Amz-Security-Token");
        return headers;
    }

    private APIGatewayProxyResponseEvent response(int statusCode, String body) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withBody(body);
    }
}