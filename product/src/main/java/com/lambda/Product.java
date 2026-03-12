package com.lambda;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class Product {
    private String product_id;  // Changed from Integer to String
    private String product_name;

    @DynamoDbPartitionKey
    public String getProduct_id() {  // Changed return type
        return product_id;
    }

    public void setProduct_id(String product_id) {  // Changed parameter type
        this.product_id = product_id;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }
}