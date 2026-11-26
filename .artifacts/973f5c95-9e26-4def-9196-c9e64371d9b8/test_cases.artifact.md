# COM411: Mobile Applications Development - Software Test Case Design Document
**Project:** Campus Lost & Found App
**Student Name:** Regson Chidziwisano
**Student ID:** Bed/Com/20/22
**Target Platform:** Android 16 (Test device: Samsung Galaxy A06)

---

## 1. Purpose and Scope
This document defines the 27 test cases for the Campus Lost & Found App based on project documentation and UI specifications. Coverage includes launch, registration, login, navigation, lost/found reporting, item lists, search, item details, contacting users, and managing a user's own posts.

---

## 2. Test Cases

| Test Case ID | Test Case Title | Type | Priority | Description / Test Steps | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **APP_LAUNCH_001** | Launch application | Positive | High | Tap app icon on Samsung Galaxy A06 and observe starting screen. | App opens without crashing and displays Login screen. |
| **AUTH_LOGIN_001** | Login with valid credentials | Positive | High | Enter valid email and password, tap Login. | Accepts credentials and opens Home screen. |
| **AUTH_LOGIN_002** | Reject incorrect credentials | Negative | High | Enter correct email and incorrect password, tap Login. | Rejects login and indicates invalid credentials. |
| **AUTH_LOGIN_003** | Block login with empty fields | Negative | Medium | Leave email/password empty, tap Login. | Blocks login and indicates required fields. |
| **AUTH_REG_001** | Register with valid details | Positive | High | Enter valid name, email, and matching passwords, tap Register. | Account is created successfully. |
| **AUTH_REG_002** | Block registration with empty fields | Negative | Medium | Leave registration fields empty, tap Register. | Blocks registration and identifies missing info. |
| **AUTH_REG_003** | Reject mismatched passwords | Negative | Medium | Enter different password and confirmation values, tap Register. | Informs user that passwords do not match. |
| **NAV_HOME_001** | Display Home screen options | Positive | High | Open Home screen and observe main options. | Presents reporting, viewing, and search options. |
| **NAV_BACK_001** | Return using Back navigation | Positive | Medium | Open secondary screen and trigger Back action. | Returns to previous screen without crashing. |
| **ITEM_LOST_001** | Enter lost-item report details | Positive | High | Tap Report Lost Item, enter name, description, location, date, contact. | Form accepts and displays entered information. |
| **ITEM_LOST_002** | Block empty lost-item report | Negative | High | Leave required fields empty in Report Lost Item, tap Submit. | Prevents submission and identifies missing fields. |
| **ITEM_FOUND_001** | Enter found-item report details | Positive | High | Tap Report Found Item, enter name, description, location, date, contact. | Form accepts and displays entered information. |
| **ITEM_FOUND_002** | Block empty found-item report | Negative | High | Leave required fields empty in Report Found Item, tap Submit. | Prevents submission and identifies missing fields. |
| **ITEM_LIST_001** | View lost and found lists | Positive | High | Open Lost Items and Found Items screens. | Displays items belonging to each category. |
| **ITEM_LIST_002** | Handle an empty item list | Negative | Medium | Open an empty category list. | Displays empty state message; app remains usable. |
| **SEARCH_001** | Search using matching keyword | Positive | High | Enter matching keyword in Search (e.g., "Backpack"). | Returns matching items. |
| **SEARCH_002** | Search using non-matching keyword | Negative | Medium | Enter non-matching query (e.g., "XYZ123"). | Shows empty state or no-results message. |
| **SEARCH_003** | Change search query | Positive | Low | Enter query, clear, and enter new query. | Results update to reflect current query. |
| **DETAILS_001** | View selected item's details | Positive | High | Select an item from list to open Item Details. | Displays item's information and supported actions. |
| **DETAILS_002** | Handle an unavailable item | Negative | Medium | Attempt to open an unavailable item. | Handles safely without crashing, showing message. |
| **CONTACT_001** | Use item's contact action | Positive | Medium | Open item details and tap contact/email action. | Displays contact info or initiates action. |
| **CONTACT_002** | Handle missing contact information | Negative | Low | Open item with blank contact info. | Does not crash; omits or indicates missing contact. |
| **ITEM_EDIT_001** | Edit the user's own post | Positive | Medium | Open user's own post, choose Edit, update and save. | Revised description is saved and displayed. |
| **ITEM_EDIT_002** | Prevent editing another user's post | Negative | High | Open another user's post. | Edit action is restricted or disabled. |
| **ITEM_DELETE_001** | Delete the user's own post | Positive | Medium | Open user's own post, choose Delete, confirm. | Post is removed from list. |
| **ITEM_DELETE_002** | Cancel post deletion | Negative | Low | Choose Delete, then cancel/dismiss prompt. | Deletion is cancelled; item remains active. |
| **APP_STABILITY_001** | Navigate repeatedly without crashing | Positive | Medium | Navigate across screens repeatedly, enter text, use Back. | App remains responsive and stable without crashing. |

---

## 3. Test Coverage Summary
- **Launch / Stability**: `APP_LAUNCH_001`, `APP_STABILITY_001`
- **Login**: `AUTH_LOGIN_001` to `AUTH_LOGIN_003`
- **Registration**: `AUTH_REG_001` to `AUTH_REG_003`
- **Home / Navigation**: `NAV_HOME_001`, `NAV_BACK_001`
- **Lost & Found Reporting**: `ITEM_LOST_001`–`002`, `ITEM_FOUND_001`–`002`
- **Item Lists**: `ITEM_LIST_001`–`002`
- **Search**: `SEARCH_001`–`003`
- **Item Details**: `DETAILS_001`–`002`
- **Contact Actions**: `CONTACT_001`–`002`
- **Post Management (Edit / Delete)**: `ITEM_EDIT_001`–`002`, `ITEM_DELETE_001`–`002`
