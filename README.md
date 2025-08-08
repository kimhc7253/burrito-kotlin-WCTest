# WCTest - Burrito Wallet Direct WalletConnect Integration

**Direct WalletConnect integration sample** for connecting to **Burrito World wallet** on **Solana chain** without using Reown modal UI.

## Key Features

- **Direct WalletConnect connection** - bypasses Reown AppKit modal
- **Burrito Wallet specific** - targets `com.burritowallet.app` package
- **Solana chain focused** - configured for Solana mainnet only
- **Custom UI** - implements own connection button and status display
- Manual session proposal with Burrito Wallet compatible namespaces

## Technical Implementation

- **No Reown Modal**: Uses `CoreClient.Pairing` and `SignClient.connect` directly
- **Specific Wallet Targeting**: Uses Android Intent with explicit package name
- **Solana Chain Configuration**: 
  - Chain ID: `solana:4sGjMW1sUnHzSxGspuhpqLDx6wiyjNtZ`
  - Methods: `solana_signTransaction`, `solana_signMessage`
- **Custom Status Management**: Manual connection state tracking

## Architecture

- `MainActivity.kt`: Custom wallet connection logic without modal
- `ReownApp.kt`: Core Reown initialization
- Direct session proposal implementation
- Burrito Wallet package detection and launch

## Sample Code Highlights

```kotlin
// Direct pairing creation
val pairing = CoreClient.Pairing.create { error -> ... }

// Solana-specific namespace for Burrito Wallet
val signNamespaces = mapOf(
    "solana" to Sign.Model.Namespace.Proposal(
        chains = listOf("solana:4sGjMW1sUnHzSxGspuhpqLDx6wiyjNtZ"),
        methods = listOf("solana_signTransaction", "solana_signMessage"),
        events = listOf()
    )
)

// Direct wallet app launch
val intent = Intent(Intent.ACTION_VIEW, Uri.parse(pairing.uri))
intent.setPackage("com.burritowallet.app")
```

## Setup

1. Create project at [https://cloud.reown.com/app](https://cloud.reown.com/app)
2. Update `projectId` in `ReownApp.kt` 
3. Install Burrito Wallet app
4. Build and test direct connection

This sample demonstrates **manual WalletConnect integration** without relying on Reown's modal interface.