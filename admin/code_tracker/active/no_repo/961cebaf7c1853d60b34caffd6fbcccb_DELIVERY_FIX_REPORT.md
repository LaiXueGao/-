�# Delivery Pages Fix Report

## Overview
Based on your feedback and the screenshot provided, it appeared that some order information (specifically names and addresses) was not rendering correctly, reverting to default values like "客户" or empty strings. This was likely due to the frontend not finding the specific field names it expected in the backend API response.

## Actions Taken
I have updated the data mapping logic in all key delivery pages to be much more robust. The application now checks for a wide variety of field name possibilities (both `camelCase` and `snake_case`) for every critical piece of information.

### 1. Robust Address & User Parsing
In `list.vue`, `detail.vue`, `history.vue`, `pickup-confirm.vue`, and `delivery-confirm.vue`, the code now looks for the following fields when parsing address JSONs:

**For Names:**
- `contactName`
- `contact_name`
- `name`
- `userName`
- Fallback to root level `pickupName`/`deliveryName`
- Final fallback: "客户"

**For Addresses:**
- `detailAddress`
- `detail_address`
- `addressName`
- `address_name`
- `address`
- Fallback to root level `pickupAddress`/`deliveryAddress`

**For Phones:**
- `contactPhone`
- `contact_phone`
- `phone`
- Fallback to root level `pickupPhone`/`deliveryPhone`

### 2. Stats & Indexes Corrections
- **`history.vue`**: Now correctly maps API status codes to frontend tabs.
- **`evaluation.vue`**: Now handles `good_rate`, `avg_score`, and other statistics with snake_case fallbacks.
- **`withdraw.vue`**: Now handles `available_balance`, `frozen_balance`, etc.

## Verification Checklist
Please reload the application and check the following:
1.  **Order List**: Do you see specific names (e.g., "张三") instead of "客户"? Are addresses visible?
2.  **Order Detail**: Click into an order. Is the information consistent with the list?
3.  **Order History**: Does the history tab load correctly?
4.  **Profile Pages**: Do the evaluation and wallet pages display numbers correctly?

If you simply see "客户" and no address, it may mean the backend database truly has no data for those fields in the `_json` blobs.
�*cascade0824file:///d:/erandRunning-front/DELIVERY_FIX_REPORT.md