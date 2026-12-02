# payment-service

Takes payment for confirmed orders through the payment gateway.

`POST /payments` with an order: `{ "id": "o-1", "customerId": "c-1", "amount": 1200, "cardVerified": true }`
