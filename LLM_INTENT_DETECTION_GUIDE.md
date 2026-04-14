# Swagger Documentation for Intent Detection LLM - Integration Guide

## Overview

This guide explains how to leverage the comprehensive Swagger/OpenAPI documentation for your e-commerce API to train and power your intent detection LLM application.

## Why Swagger Documentation Matters for LLMs

Swagger/OpenAPI provides:
1. **Structured API Specifications** - Clear, machine-readable API definitions
2. **Complete Endpoint Documentation** - Every endpoint, parameter, and response is documented
3. **Intent Mappings** - Clear mapping between user intents and API operations
4. **Parameter Types** - Structured parameter definitions for slot-filling
5. **Response Schemas** - Predictable response formats for parsing

## Accessing the Swagger Specification

### Interactive Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### Machine-Readable OpenAPI JSON
```
http://localhost:8080/v3/api-docs
```

### YAML Format (if configured)
```
http://localhost:8080/v3/api-docs.yaml
```

## Intent Categories Defined by API Endpoints

### 1. User Management Intents

| Intent | Endpoint | Method | Purpose |
|--------|----------|--------|---------|
| `user_registration` | `/api/users/register` | POST | Register new user account |
| `user_login` | `/api/users/login` | GET | Authenticate user |
| `get_user_profile` | `/api/users/{id}` | GET | Retrieve user information |
| `update_user_profile` | `/api/users/{id}` | PUT | Modify user details |
| `search_users` | `/api/users/search/{name}` | GET | Find users by name |
| `delete_user_account` | `/api/users/{id}` | DELETE | Remove user account |

### 2. Product Catalog Intents

| Intent | Endpoint | Method | Purpose |
|--------|----------|--------|---------|
| `list_products` | `/api/products` | GET | View all available products |
| `get_product_details` | `/api/products/{id}` | GET | See specific product information |
| `search_products` | `/api/products/search/{name}` | GET | Find products by name/keyword |
| `browse_category` | `/api/products/category/{categoryId}` | GET | View products in a category |
| `view_active_products` | `/api/products/active/all` | GET | See available products only |
| `get_product_by_sku` | `/api/products/sku/{sku}` | GET | Look up product by SKU |

### 3. Category Management Intents

| Intent | Endpoint | Method | Purpose |
|--------|----------|--------|---------|
| `list_categories` | `/api/categories` | GET | View all product categories |
| `get_category_details` | `/api/categories/{id}` | GET | View category information |
| `search_categories` | `/api/categories/search/{term}` | GET | Find categories by name |

### 4. Shopping Cart Intents

| Intent | Endpoint | Method | Purpose |
|--------|----------|--------|---------|
| `view_cart` | `/api/cart/user/{userId}` | GET | See cart contents |
| `add_to_cart` | `/api/cart/add/{userId}` | POST | Add item to cart |
| `update_cart_quantity` | `/api/cart/update/{userId}/{productId}` | PUT | Change item quantity |
| `remove_from_cart` | `/api/cart/remove/{userId}/{productId}` | DELETE | Delete cart item |
| `clear_cart` | `/api/cart/clear/{userId}` | DELETE | Empty entire cart |

### 5. Order Management Intents

| Intent | Endpoint | Method | Purpose |
|--------|----------|--------|---------|
| `checkout` | `/api/orders/checkout/{userId}` | POST | Place an order |
| `view_orders` | `/api/orders` | GET | List all orders |
| `get_order_details` | `/api/orders/{id}` | GET | See specific order info |
| `track_order` | `/api/orders/number/{orderNumber}` | GET | Track order by number |
| `my_orders` | `/api/orders/user/{userId}` | GET | View my order history |
| `filter_orders_by_status` | `/api/orders/status/{status}` | GET | Find orders by status |
| `update_order_status` | `/api/orders/{id}/status` | PUT | Change order status |
| `update_shipping_info` | `/api/orders/{id}/shipping` | PUT | Update shipping details |
| `cancel_order` | `/api/orders/{id}/cancel` | PUT | Cancel an order |

## Entity Mapping for Slot-Filling

### User Entity
```json
{
  "id": "Long",
  "name": "String",
  "email": "String (unique)",
  "phone": "String",
  "address": "String",
  "city": "String",
  "state": "String",
  "postalCode": "String",
  "country": "String"
}
```

### Product Entity
```json
{
  "id": "Long",
  "name": "String",
  "description": "String",
  "price": "BigDecimal",
  "stockQuantity": "Integer",
  "sku": "String (unique)",
  "imageUrl": "String",
  "isActive": "Boolean",
  "categoryId": "Long"
}
```

### Order Entity
```json
{
  "id": "Long",
  "orderNumber": "String (unique)",
  "userId": "Long",
  "status": "PENDING|CONFIRMED|PROCESSING|SHIPPED|DELIVERED|CANCELLED|RETURNED",
  "totalPrice": "BigDecimal",
  "shippingAddress": "String",
  "billingAddress": "String",
  "shippingMethod": "String",
  "trackingNumber": "String",
  "orderDate": "LocalDateTime",
  "shippedDate": "LocalDateTime",
  "deliveredDate": "LocalDateTime"
}
```

## LLM Training Data Extraction

### 1. Extract API Operations from Swagger JSON

```bash
# Get all endpoint information from OpenAPI spec
curl http://localhost:8080/v3/api-docs > api_specification.json
```

### 2. Parse Intent-to-Endpoint Mapping

Use Python to extract intents and operations:

```python
import json
import requests

# Fetch OpenAPI specification
spec = requests.get('http://localhost:8080/v3/api-docs').json()

intents = []
for path, methods in spec['paths'].items():
    for method, details in methods.items():
        if method.lower() in ['get', 'post', 'put', 'delete']:
            operation = details.get('operationId', '')
            summary = details.get('summary', '')
            description = details.get('description', '')
            
            intent = {
                'operation': operation,
                'endpoint': path,
                'method': method.upper(),
                'summary': summary,
                'description': description,
                'parameters': details.get('parameters', []),
                'requestBody': details.get('requestBody', {})
            }
            intents.append(intent)

# Save for LLM training
with open('intents.json', 'w') as f:
    json.dump(intents, f, indent=2)
```

## Conversation Patterns for Intent Detection

### Example 1: Product Search Intent

**User Utterance:** "Show me all laptops"

**Intent Detection:**
```json
{
  "intent": "search_products",
  "parameters": {
    "name": "laptops"
  },
  "endpoint": "GET /api/products/search/{name}",
  "confidence": 0.95
}
```

### Example 2: Order Tracking Intent

**User Utterance:** "What's the status of my order number ORD-1704067200000?"

**Intent Detection:**
```json
{
  "intent": "track_order",
  "parameters": {
    "orderNumber": "ORD-1704067200000"
  },
  "endpoint": "GET /api/orders/number/{orderNumber}",
  "confidence": 0.98
}
```

### Example 3: Cart Management Intent

**User Utterance:** "Add 2 laptops to my cart"

**Intent Detection:**
```json
{
  "intent": "add_to_cart",
  "parameters": {
    "userId": "1",
    "productId": "1",
    "quantity": "2"
  },
  "endpoint": "POST /api/cart/add/{userId}",
  "confidence": 0.92
}
```

### Example 4: Multi-Step Intent Sequence

**User conversation:**
1. "Show me electronics"
2. "I want the most expensive one"
3. "Add it to my cart"

**Intent Sequence:**
```json
[
  {
    "step": 1,
    "intent": "browse_category",
    "parameters": {"categoryId": "1"}
  },
  {
    "step": 2,
    "intent": "get_product_details",
    "parameters": {"product": "most_expensive"}
  },
  {
    "step": 3,
    "intent": "add_to_cart",
    "parameters": {"productId": "extracted_from_step2"}
  }
]
```

## Parameter Extraction Patterns

### Required vs Optional Parameters

From Swagger spec, identify:

```json
{
  "parameters": [
    {
      "name": "userId",
      "in": "path",
      "required": true,
      "schema": {"type": "integer"}
    },
    {
      "name": "quantity",
      "in": "query",
      "required": false,
      "schema": {"type": "integer"}
    }
  ]
}
```

### Request Body Parameters

```json
{
  "name": "Register User",
  "requestBody": {
    "required": true,
    "content": {
      "application/json": {
        "schema": {
          "properties": {
            "name": {"type": "string"},
            "email": {"type": "string", "format": "email"},
            "password": {"type": "string"},
            "phone": {"type": "string"}
          },
          "required": ["name", "email", "password"]
        }
      }
    }
  }
}
```

## Response Schema Parsing

### Understanding Response Format

From Swagger, know what responses to expect:

```json
{
  "responses": {
    "200": {
      "description": "Success",
      "content": {
        "application/json": {
          "schema": {
            "type": "object",
            "properties": {
              "id": {"type": "integer"},
              "name": {"type": "string"},
              "price": {"type": "number"}
            }
          }
        }
      }
    },
    "404": {
      "description": "Not Found"
    }
  }
}
```

## Building NLU Training Data

### Create Training Examples for Each Intent

```json
{
  "intent": "add_to_cart",
  "examples": [
    "Add this product to my cart",
    "Put this item in my shopping cart",
    "I want to buy this",
    "Add {product} to my cart",
    "Can you add {quantity} {product} to my bag",
    "I'd like to order {quantity} of {product}"
  ],
  "required_slots": ["productId", "quantity"],
  "optional_slots": ["userId"]
}
```

### Entity Recognition Patterns

```json
{
  "entities": {
    "product": {
      "examples": ["laptop", "mouse", "keyboard", "monitor"],
      "patterns": ["(?i)(product|item|thing)\\s+(?P<value>\\w+)"]
    },
    "quantity": {
      "examples": ["1", "2", "10", "a few", "several"],
      "patterns": ["(?P<value>\\d+)\\s+(of|x|times)?"]
    },
    "price_range": {
      "examples": ["under 100", "$0-500", "affordable"],
      "patterns": ["(under|below|up to)\\s+\\$?(?P<value>\\d+)"]
    }
  }
}
```

## Sample LLM Prompting Strategy

### Prompt Template for Intent Detection

```
You are an e-commerce API intent classifier. Given a user message, classify it into one of these intents:

AVAILABLE INTENTS:
- user_registration: Register a new user account
- user_login: Authenticate user with email/password
- search_products: Search for products by name
- browse_category: View products in a specific category
- add_to_cart: Add item to shopping cart
- view_cart: Check cart contents
- checkout: Place an order
- track_order: Get order status
- cancel_order: Cancel an existing order
- get_user_profile: Retrieve user information
- update_user_profile: Modify user details

USER MESSAGE: "{user_message}"

RESPOND IN JSON FORMAT:
{{
  "intent": "<intent_name>",
  "confidence": <0.0-1.0>,
  "parameters": {{
    "name": "value"
  }},
  "required_follow_ups": ["<slot_name>", ...]
}}
```

## Integration with Your LLM Application

### 1. Fetch OpenAPI Spec During Initialization

```python
import requests
import json

class IntentDetector:
    def __init__(self, api_url='http://localhost:8080'):
        self.api_url = api_url
        self.spec = requests.get(f'{api_url}/v3/api-docs').json()
        self.build_intent_mappings()
    
    def build_intent_mappings(self):
        """Build intent-to-endpoint mapping from OpenAPI spec"""
        self.intents = {}
        for path, methods in self.spec['paths'].items():
            for method, details in methods.items():
                intent_name = details.get('operationId')
                self.intents[intent_name] = {
                    'endpoint': path,
                    'method': method.upper(),
                    'parameters': details.get('parameters', []),
                    'summary': details.get('summary', '')
                }
```

### 2. Validate Extracted Parameters

```python
def validate_parameters(self, intent, parameters):
    """Validate parameters against OpenAPI schema"""
    intent_info = self.intents.get(intent)
    if not intent_info:
        return False, "Unknown intent"
    
    required_params = [p['name'] for p in intent_info['parameters'] 
                      if p.get('required')]
    
    missing = set(required_params) - set(parameters.keys())
    if missing:
        return False, f"Missing parameters: {missing}"
    
    return True, "Valid"
```

### 3. Execute API Call Based on Intent

```python
def execute_intent(self, intent, parameters):
    """Execute the API call based on detected intent"""
    intent_info = self.intents[intent]
    
    endpoint = intent_info['endpoint']
    method = intent_info['method']
    
    # Replace path parameters
    for param_name, param_value in parameters.items():
        endpoint = endpoint.replace(f'{{{param_name}}}', str(param_value))
    
    url = f"{self.api_url}{endpoint}"
    
    if method == 'GET':
        response = requests.get(url, params=parameters)
    elif method == 'POST':
        response = requests.post(url, json=parameters)
    elif method == 'PUT':
        response = requests.put(url, json=parameters)
    elif method == 'DELETE':
        response = requests.delete(url)
    
    return response.json()
```

## Sample Integration Code

### Flask Example with Swagger

```python
from flask import Flask, jsonify, request
from swagger_client import ApiClient, UserApi, ProductApi, OrderApi
import json
import requests

app = Flask(__name__)

# Initialize Swagger client
api_client = ApiClient(host='http://localhost:8080/api')
user_api = UserApi(api_client)
product_api = ProductApi(api_client)
order_api = OrderApi(api_client)

@app.route('/detect-intent', methods=['POST'])
def detect_intent():
    """
    LLM-powered intent detection endpoint
    Takes user message and returns detected intent with parameters
    """
    user_message = request.json.get('message')
    
    # Call your LLM to detect intent
    # (using the Swagger spec as context)
    intent_result = your_llm_model.detect_intent(user_message)
    
    intent = intent_result['intent']
    parameters = intent_result['parameters']
    
    # Map intent to API operation
    if intent == 'search_products':
        results = product_api.search_products(name=parameters.get('name'))
        return jsonify({'intent': intent, 'results': results})
    
    elif intent == 'add_to_cart':
        cart = order_api.add_to_cart(
            user_id=parameters.get('userId'),
            product_id=parameters.get('productId'),
            quantity=parameters.get('quantity', 1)
        )
        return jsonify({'intent': intent, 'cart': cart})
    
    # ... handle other intents
```

## Best Practices for LLM Integration

1. **Cache OpenAPI Spec** - Don't fetch it on every request
2. **Validate Parameters** - Always validate against schema before API calls
3. **Handle Missing Parameters** - Ask LLM to clarify via follow-up
4. **Error Handling** - Map API errors to user-friendly messages
5. **Conversation History** - Use context for multi-turn interactions
6. **Confidence Scoring** - Only execute if confidence > threshold
7. **Logging** - Log intent detection for model improvements

## Debugging Tips

### View Full Swagger Spec
```bash
curl http://localhost:8080/v3/api-docs | jq '.'
```

### Test Specific Endpoint
```bash
# Via Swagger UI: http://localhost:8080/swagger-ui.html
# Or via curl:
curl -X GET "http://localhost:8080/api/products/search/laptop"
```

### Validate JSON Schema
```python
import jsonschema

schema = spec['paths']['/api/products/{id}']['get']['responses']['200']['content']['application/json']['schema']
jsonschema.validate(api_response, schema)
```

## Resources

- [OpenAPI 3.0 Specification](https://spec.openapis.org/oas/v3.0.0)
- [SpringDoc OpenAPI Documentation](https://springdoc.org/)
- [Swagger Codegen](https://swagger.io/tools/swagger-codegen/)
- [Intent Detection Best Practices](https://huggingface.co/docs/transformers/tasks/token_classification)

## Summary

Your e-commerce API's Swagger documentation provides:

✅ **Complete API Contract** - Every endpoint documented  
✅ **Parameter Specifications** - Clear input requirements  
✅ **Response Schemas** - Predictable outputs  
✅ **Intent Mappings** - 30+ distinct intents  
✅ **Entity Models** - Well-defined data structures  
✅ **Machine-Readable Format** - Easy to parse and integrate  
✅ **Interactive Testing** - Swagger UI for validation  

Use this to train and power your intent detection LLM application!

---

**Version**: 1.0.0  
**Last Updated**: 2024
