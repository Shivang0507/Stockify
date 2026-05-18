# Stockify — Enterprise SaaS Inventory & POS Platform

Stockify is a production-grade, highly secure, and multi-tenant Mobile ERP & Point-of-Sale (POS) application built for Android. The platform features strict role-based data isolation, real-time analytics, purchase lifecycle management, a retail POS barcode workflow, and a high-performance modern user interface.

## 🚀 Key Features

*   **100% Secure Backend Multi-Tenancy**: Data is fully isolated at the Firebase Realtime Database level via complex security rules. Users belonging to `Company A` can never query or manipulate records of `Company B`.
*   **POS-Style Quick Sell Scanner**: Instantly launches a hardware-accelerated camera barcode scanner or query browser. Displays a premium cashier bottom sheet supporting real-time quantity scaling, Cash/Card/UPI payment chips, live change-due calculations, and secure atomic stock sales.
*   **ERP Purchase Management Module**: Tracks supplier transactions, cost prices, and automatically replenishes product stock atomically.
*   **Bottom Navigation Fragment Architecture**: Completely modernized tab-based navigation hosting modular Fragments (`Dashboard`, `Products`, `Sales`, `Analytics`, `Profile`) without text overlaps.
*   **Category-Specific Perishables Tracking**: Expiry Date field is dynamically shown only when the product category is "Food" or "food", utilizing a native calendar DatePicker selector (YYYY-MM-DD) instead of manual text inputs.
*   **Role-Based Access Control (RBAC)**: Supports roles (`Admin`, `Staff`, `Viewer`) with both client-side UI gating and strict backend database enforcement.
*   **High Performance**: Firebase database indexing prevents heavy query overhead, and Facebook Shimmer skeleton loading yields an instantaneous UI response.
*   **Real-time Analytics Engine**: Dynamically calculates total gross revenue, estimated net profits, and average margin percentages across sales records with a smart 30% profit fallback for older/unspecified legacy items.

---

## 🛠️ Technology Stack

*   **Platform**: Android (Min SDK 24, Target SDK 34)
*   **Language**: Java (Modern Android SDK)
*   **Database**: Firebase Realtime Database
*   **Authentication**: Firebase Authentication (Email/Password & JWT Session Token)
*   **UI/UX Framework**: Material Design 3 (M3)
*   **Visual Enhancements**: Facebook Shimmer Layout (Skeleton loading animations)
*   **Analytics Engine**: MPAndroidChart (High-fidelity line and bar rendering)

---

## 📂 Codebase Architecture & Structure

```
Stockify/
├── database.rules.json         # Strict Firebase security rules & indexes
├── APP_FLOW.md                 # Thorough navigation & logic flow explanation
└── app/src/main/java/com/example/my_inventory_2/
    ├── MainActivity.java       # Fragment Host & Session Guard
    ├── SplashActivity.java     # Secure bootstrapper
    ├── LoginActivity.java      # Auth & session downloader
    ├── SignupActivity.java     # Mapped multi-tenant organization creation
    ├── DashboardFragment.java  # Metrics visualizer & Chart engine
    ├── ProductsFragment.java   # Shimmering inventory browser & wired action listeners
    ├── SalesFragment.java      # Transaction ledger
    ├── AnalyticsFragment.java  # Financial profits calculator
    ├── ProfileFragment.java    # Session & RBAC overview
    ├── AddProductActivity.java # Expiry DatePicker and dynamic Food category visibility
    ├── EditProductActivity.java # Expiry DatePicker and category visibility persistence
    ├── RoleManager.java        # Client-side permission gates
    ├── SessionManager.java     # SharedPreferences secure session store
    ├── InventoryMovementManager.java  # Concurrency-safe atomic transaction runner
    └── AddPurchaseBottomSheetFragment.java # ERP purchasing system
```

---

## 🔒 Firebase Security Rules Summary

Our multi-tenant architecture is protected by `database.rules.json`. It guarantees:
1. **User Node Privacy**: Users can only read/write their own user object at `/users/$uid`.
2. **Company Isolation**: A user must belong to the target company to query its data:
   `auth.token.email != null && root.child('users').child(auth.uid).child('companyId').val() === $companyId`
3. **Database Indexing**:
   ```json
   "products": {
       ".indexOn": ["barcodeLowercase", "productNameLowercase", "categoryId", "isDeleted"]
   },
   "sales": {
       ".indexOn": ["createdAt", "timestamp", "actionType"]
   }
   ```

---

## 🛠️ Build & Installation

### Prerequisites
1. Android Studio Jellyfish (or newer).
2. JDK 17.
3. An active Firebase Project (linked with `google-services.json` in the `/app` folder).

### Compiling and Running
To build the project in debug mode, run:
```bash
./gradlew assembleDebug
```

For full details about the screen sequences, checkout routes, and business rules, please refer to **[APP_FLOW.md](file:///d:/MyInventory2/APP_FLOW.md)**.
