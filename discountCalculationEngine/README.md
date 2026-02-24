# Discount Calculation Engine

A Spring Boot-based microservice for calculating multi-layered discounts on shopping cart orders. The engine handles customer tiers, product category promotions, coupons, and payment method discounts with specific stacking and rounding rules.

## Prerequisites

- **Docker** and **Docker Compose** installed on your system.

## How to Run

To build and start the application along with its database using Docker:

```bash
docker compose up --build
```

The application will be available at `http://localhost:8080`.

## API Documentation

### Confirm Order / Calculate Discounts

Calculates the final order amount after applying all eligible discount rules.

- **URL:** `/v1/api/carts/order`
- **Method:** `POST`
- **Content-Type:** `application/json`

#### Request Body
```json
{
  "customerTiers": "GOLD",
  "paymentMethod": "WALLET",
  "couponCode": "WELCOME10",
  "items": [
    {
      "product": {
        "sku": "ELE005",
        "name": "Apple MacBook Pro 14-inch M3",
        "category": "ELECTRONICS",
        "unitPrice": 2352.93
      },
      "quantity": 2
    },
    {
      "product": {
        "sku": "FAS005",
        "name": "Men's Running Sneakers",
        "category": "FASHION",
        "unitPrice": 126
      },
      "quantity": 2
    },
    {
      "product": {
        "sku": "OTH002",
        "name": "Wooden Dining Table Set",
        "category": "OTHER",
        "unitPrice": 934.96
      },
      "quantity": 1
    }
  ]
}
```

#### Response Data
```json
{
    "success": true,
    "message": "Order confirmed successfully",
    "data": {
        "customerTier": "GOLD",
        "items": [...],
        "paymentMethod": "WALLET",
        "couponCode": "WELCOME10",
        "totalAmount": 5892.82,
        "discountAmount": 1153.82,
        "finalAmount": 4739.0,
        "appliedRules": [
            {
                "ruleName": "Customer Tier Discount",
                "discountAmount": 589.282,
                "description": "GOLD tier discount (10%) on eligible items"
            },
            {
                "ruleName": "Fashion Promotion",
                "discountAmount": 37.8,
                "description": "15% off fashion for buying 2+ items"
            },
            {
                "ruleName": "Coupon Discount",
                "discountAmount": 526.5738,
                "description": "WELCOME10: 10% off subtotal (max 2,000)"
            }
        ],
        "warning": null
    }
}
```

## Implementation Assumptions & Rules

1.  **Rule Order & Stacking:** 
    *   **Step 1:** Primary Strategies (Customer Tier & Category Promotions) apply first and stack.
    *   **Step 2:** Coupon Discount applies to the remaining balance after Step 1.
    *   **Step 3:** Payment Method Discount applies last to the remaining balance after Step 2.
2.  **Rounding (Rule 5):** The final payable amount is rounded to the nearest integer using `HALF_UP` strategy. The total discount reflects the difference between the subtotal and the rounded final amount.
3.  **Validation:** 
    *   Product unit prices cannot be negative.
    *   Item quantities must be greater than 0.
4.  **Database Integration:** Products are identified by SKU. If the `id` is missing in the request, the application attempts to resolve it from the database using the SKU.
