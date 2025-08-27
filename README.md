# Donation App with Stripe Terminal Integration

This Android app integrates Stripe Terminal SDK to enable tap-to-pay and insert card functionality for donations.

## Features

- **User Authentication**: Sign up and sign in with API integration
- **Stripe Terminal Integration**: Support for tap-to-pay and insert card payments
- **Dynamic Data Storage**: Saves user data including Stripe credentials dynamically
- **Bluetooth Card Reader Support**: Discovers and connects to Stripe-compatible card readers

## API Integration

### Authentication Endpoints
- **Registration**: `https://api-staging-cardreader.xepos.co.uk/api/registration-mobile`
- **Login**: `https://api-staging-cardreader.xepos.co.uk/api/login`
- **Connection Token**: `https://api-staging-cardreader.xepos.co.uk/api/connection-token`

### Response Format
```json
{
    "success": true,
    "data": {
        "id": 40,
        "stripeId": "acct_1S0QLlPI35FxiKoz",
        "firstName": "John",
        "lastName": "Doe",
        "email": "johnn.doe12@example.com",
        "phone": "+447900896574",
        "role": "User",
        "locationId": "tml_GKqtcw4KUggNXQ",
        "businessType": "SoleTrader",
        "token": "71|HonNRTYWb5loDyyW1TePfvA7UGyBypxgFppYMASO144b204b"
    },
    "message": "User is logged in successfully"
}
```

## Implementation Details

### Key Components

1. **AuthFragment**: Handles user registration and login, saves Stripe data
2. **UserPrefs**: Manages user data storage including `stripeId`, `locationId`, and `token`
3. **StripeTokenProvider**: Provides connection tokens for Stripe Terminal SDK
4. **TakePaymentFragment**: Main payment processing with Stripe Terminal integration
5. **PaymentFragment**: Payment method selection screen

### Stripe Terminal Flow

1. **Initialization**: Terminal SDK initialized with connection token provider
2. **Reader Discovery**: Bluetooth discovery for available card readers
3. **Connection**: Connect to selected reader
4. **Payment Processing**: 
   - Create payment intent
   - Collect payment method (insert/tap/swipe)
   - Confirm payment
5. **Success**: Navigate to thank you screen

### Permissions Required

- `INTERNET`: API communication
- `ACCESS_FINE_LOCATION`: Bluetooth discovery
- `NFC`: Tap-to-pay functionality
- `BLUETOOTH`: Card reader connection
- `BLUETOOTH_ADMIN`: Bluetooth management
- `BLUETOOTH_CONNECT`: Connect to devices
- `BLUETOOTH_SCAN`: Discover devices

## Setup Instructions

1. **Dependencies**: Stripe Terminal SDK 3.0.0 is included
2. **API Keys**: Configure your Stripe keys in the backend
3. **Permissions**: App requests all necessary permissions on first launch
4. **Testing**: Use Stripe test cards for development

## Usage Flow

1. User creates account or signs in
2. Stripe credentials are saved automatically
3. User selects donation amount
4. User chooses card payment method
5. App discovers and connects to card reader
6. User inserts, taps, or swipes card
7. Payment is processed through Stripe
8. Success confirmation and thank you screen

## Security Notes

- All sensitive data is stored securely in SharedPreferences
- API tokens are used for authentication
- Stripe handles PCI compliance
- No card data is stored locally

## Troubleshooting

- Ensure Bluetooth is enabled
- Check location permissions for reader discovery
- Verify API endpoints are accessible
- Confirm Stripe account configuration
