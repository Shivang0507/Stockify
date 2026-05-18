# Stockify — Full Application Flow Architecture

This document describes the comprehensive end-to-end execution, navigation, and data flow of the enterprise-grade **Stockify** SaaS platform.

```mermaid
graph TD
    A[SplashActivity] -->|Auth & Session Valid?| B[MainActivity]
    A -->|No Session/Auth?| C[LoginActivity]
    
    C -->|New Account?| D[SignupActivity]
    C -->|Success Login| B
    
    D -->|Register Company| B
    D -->|Join Company via Invite Code| B

    B -->|Navigation Bar| F[DashboardFragment]
    B -->|Navigation Bar| G[ProductsFragment]
    B -->|Navigation Bar| H[SalesFragment]
    B -->|Navigation Bar| I[AnalyticsFragment]
    B -->|Navigation Bar| J[ProfileFragment]

    F -->|Quick Sell FAB| K[QuickSellBottomSheetFragment]
    G -->|Edit Button| L[EditProductActivity]
    G -->|Stock Button| M[StockManager Dialog]
    G -->|Delete Button| N[Soft Delete Confirmation]
    H -->|Click Item| O[ReceiptGenerator]
    J -->|Admin Only| P[UserManagementActivity]
    J -->|Admin Only| Q[CompanySettingsActivity]
```

---

## 1. App Initialization & Session Protection Flow

### Entry Point (`SplashActivity`)
1. App boots into `SplashActivity` with a custom branded **STOCKIFY** visual layout.
2. It requests current Firebase Auth status (`FirebaseAuth.getInstance().getCurrentUser()`) and cross-checks the local `SessionManager` using `hasCompany()`.
3. **Branch A**: If the user is authenticated *and* SharedPreferences contains valid company data, it starts `MainActivity` and calls `finish()`.
4. **Branch B**: If either is missing, it routes the user to `LoginActivity`.

### Security Gatekeeper (`MainActivity`)
During process creation or state restoration, `MainActivity`'s `onCreate()` executes an additional runtime guard:
- If `FirebaseAuth.getCurrentUser() == null` or `SessionManager.hasCompany()` is false, it intercepts execution, kills the activity stack, and redirects to `LoginActivity` to prevent unauthenticated database crashes.
- Global top paddings are applied using `fitsSystemWindows="true"` on the layout container to prevent overlaps with the phone's notification bar or status drawer.

---

## 2. Authentication & Multi-Tenant Onboarding

### Sign In Workflow (`LoginActivity`)
1. User enters their credentials.
2. The app signs the user into Firebase Auth.
3. Upon success, the app fetches user metadata from `users/{uid}` in the Firebase Realtime Database.
4. It reads the user's mapped `companyId` and queries `companies/{companyId}/info/companyName`.
5. It saves the complete session configuration (`uid`, `companyId`, `companyName`, `role`, `name`) in SharedPreferences via `SessionManager`.
6. Routes the user into the main activity container.

### Sign Up / Organization Setup (`SignupActivity`)
Users have two paths during signup:
- **Path 1: Create a New Company**
  1. User registers their email and password.
  2. The system generates a secure, random 6-character alpha-numeric `Invite Code`.
  3. It writes a new company entry to `/companies/{companyId}` (with default settings, memberships, and metadata) and links the invite code under `/invite_codes/{code}`.
  4. The registering user is designated as the **Admin** (`role = "admin"`).
  5. The session is saved, and they enter the app.
  
- **Path 2: Join an Existing Company**
  1. User enters the target company's `Invite Code`.
  2. The system queries `/invite_codes/{code}` to locate the corresponding `companyId`.
  3. If valid, the user is registered under `/users/{uid}` with a default **Staff** role (`role = "staff"`) and is dynamically joined as a member of the company.

---

## 3. Core Workspace & Tab Navigation (`MainActivity`)

`MainActivity` hosts a premium Material 3 bottom navigation layout without any text or icon overlaps, supporting transitions between 5 Fragments:

### A. Dashboard (`DashboardFragment`)
- **Key Metrics**: Fetches real-time snapshots of total products, low-stock items, out-of-stock items, total sales count, today's revenue, and total inventory value.
- **Dynamic Charting**: Automatically populates a `LineChart` showing revenue trends over the last 7 days.
- **POS-Style Quick Sell**: Click on the prominent Quick Sell Floating Action Button instantly opens a camera scanner or barcode search bar. If the product exists, it launches the professional **Sell Bottom Sheet** detailing pricing, UPI/Cash/Card payment chips, live total calculations, and custom received cash/change calculator.

### B. Product Directory (`ProductsFragment`)
- **Perceived Speed**: Initiates with a Facebook `ShimmerFrameLayout` displaying loading skeletons.
- **Interactive Search**: Filters the list on the fly by scanning barcodes or typing product details.
- **Operations Gating & UI Listeners**: Checks `RoleManager.canWrite()` and `RoleManager.canDelete()`.
  - **Edit Button**: Opens `EditProductActivity` with selected item ID.
  - **Stock Button**: Opens a secure increment/decrement stock adjustments dialog.
  - **Delete Button**: Prompts a `MaterialAlertDialogBuilder` confirmation dialog to mark the product as soft-deleted (`deleted = true`) in Firebase and logs it to the Audit Log.

### C. Transaction History (`SalesFragment`)
- Shows a list of past transactions.
- Tapping on a sale item launches `ReceiptGenerator` to assemble a modern receipt with transactional details (total price, invoice ID, and date).

### D. Financial Analytics (`AnalyticsFragment`)
- Queries company checkouts dynamically from Firebase `/sales`.
- Calculates total gross revenue, cost price totals, and estimated profit metrics.
- Computes real-time **Average Margin Percentage** using formula:
  $$\text{Average Margin (\%)} = \left( \frac{\text{Total Profit}}{\text{Total Revenue}} \right) \times 100$$
- Includes a smart **30% fallback margin** for older or unspecified legacy products that do not contain a cost price field.

### E. Corporate Profile (`ProfileFragment`)
- Renders the current user's profile card and role.
- **Manage Users Button**: Gated for **Admins only**. Navigates to `UserManagementActivity` to update staff roles or terminate active memberships.
- **Company Settings Button**: Gated for **Admins only**. Navigates to `CompanySettingsActivity` to view, copy, share, or regenerate invite codes.
- **Logout Sequence**: Clears Firebase Auth, purges SharedPreferences via `SessionManager.clearSession()`, and returns the app back to `LoginActivity`.

---

## 4. ERP Inventory replenishment & Purchasing Flow

```
[Supplier + Product Input] 
       ↓
[AddPurchaseBottomSheet] -> Gated by RoleManager.canWrite()
       ↓
[Write purchase node] -> Writes transaction to companies/$companyId/purchases
       ↓
[Run Transaction] -> InventoryMovementManager updates quantity atomically
       ↓
[Stock Logs & Audit] -> Writes to companies/$companyId/stock_logs
```

1. Admin or Staff opens the **Purchases Activity** (accessible via Dashboard/Shortcuts) and clicks **Add Purchase**.
2. `AddPurchaseBottomSheetFragment` pops up and checks permissions.
3. The spinner dropdowns dynamically load active **Suppliers** and non-deleted **Products** from the company database.
4. User enters quantity and the raw unit cost price. The total purchase cost is calculated in real time.
5. Upon saving:
   - Registers a `Purchase` record containing invoice-style metadata under `/companies/{companyId}/purchases`.
   - Calls `InventoryMovementManager.perform(..., product, "IN", ...)` which executes an atomic transaction at `/companies/{companyId}/products/{productId}/quantity` to increment the stock (preventing concurrency race conditions).
   - Writes a historic record to `/companies/{companyId}/stock_logs` documenting the transaction, previous stock count, new stock count, operator name, and timestamps.
   - Automatically writes the new unit cost to the product's `/costPrice` field in the database.

---

## 5. Expiry Date & Perishables Flow

### Dynamic Expiry Input Visibility
- **Add Product Screen** (`AddProductActivity`): An item selection listener on the `categorySpinner` dynamically displays the `Expiry Date` field ONLY when the category matches **`Food`** or **`food`**. If a non-food category is selected, the expiry layout is completely hidden (`View.GONE`) and its content is cleared.
- **Edit Product Screen** (`EditProductActivity`): When loading a product, the code checks the product's category. If set to `"Food"`, it automatically makes the `Expiry Date` layout visible.

### DatePicker Modal Integration
- Direct text entry is blocked by setting `android:focusable="false"` and `android:clickable="true"` on the layout's `expiryEt` elements.
- Clicking the field pops up a native **DatePickerDialog** calendar.
- The selected date is formatted and saved to Firebase dynamically as `YYYY-MM-DD` (e.g. `2026-05-18`).
