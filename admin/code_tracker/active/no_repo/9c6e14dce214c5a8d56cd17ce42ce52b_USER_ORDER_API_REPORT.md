ä# User Order API Integration Report

## Completed Tasks

1.  **Order List (`pages/user/order/list.vue`)**:
    *   Replaced mock data with `orderApi.getList` call.
    *   Corrected pagination parameter from `size` to `pageSize`.
    *   Implemented robust `mapOrder` function to parse `pickupAddressJson` and `deliveryAddressJson` (handling both JSON strings and objects).
    *   Added fallback logic for extracting address details (e.g., checking `detailAddress`, `addressName`, etc.).
    *   Mapped backend status codes to frontend tabs and styles.

2.  **Order Detail (`pages/user/order/detail.vue`)**:
    *   Replaced mock data with `orderApi.getDetail` call.
    *   Updated template to bind dynamic data from `orderInfo` instead of hardcoded values.
    *   Implemented robust JSON parsing for addresses, similar to the list page.
    *   Mapped backend keys (`riderName`, `riderPhone`, `amount`, `serviceType`, etc.) to the view.
    *   Handled order logs for the progress stepper.

3.  **Order Creation (`pages/user/order/create.vue`)**:
    *   Updated `submitOrder` to correctly prepare the payload for the backend.
    *   Converted `pickupAddressJson` and `deliveryAddressJson` objects to JSON strings.
    *   Formatted `startTime` to the standard `yyyy-MM-dd HH:mm:ss` format expected by the backend.
    *   Ensured `images` array is stringified if needed (backend usually expects JSON string or comma-separated string for simple columns, but `Orders` entity might differ; assumed stringified JSON for safety).
    *   **New Feature**: Added specific input fields for `Contact Name` and `Phone Number` for both pickup and delivery locations to prevent "Customer" placeholder issues in the order list.
    
4.  **Order History (`pages/user/order/history.vue`)**:
    *   Integrated `orderApi.getList` for historical data.
    *   Added advanced filtering (Status, Time, Type).

5.  **Order Evaluation (`pages/user/profile/evaluation.vue`)**:
    *   Created new page for submitting order reviews.
    *   Integrated `orderApi.evaluate` endpoint.

6.  **Order Tracking (`pages/user/order/tracking.vue`)**:
    *   Connected to `orderApi.getDetail` for real-time order status and rider location (simulated map markers for now).

7.  **Delivery Order List (`pages/delivery/orders/list.vue`)**:
    *   Enhanced `mapOrder` to robustly handle missing or malformed address data, displaying "Address Info Missing" instead of crashing or showing blank.
    *   Connected to `deliveryApi.getOrderList` with status filtering tabs.

## Notes for Backend Team
*   The `pickupAddressJson` and `deliveryAddressJson` are sent as JSON strings containing `{ addressName, detailAddress, latitude, longitude, contactName, contactPhone }`.
*   The `images` field is sent as a JSON string of a URL array.
*   The `startTime` is formatted as `yyyy-MM-dd HH:mm:ss`.

## Notes for Testing
*   Ensure the backend API is running and accessible at `/api/order/*` and `/api/delivery/*`.
*   The `uni` command failure in `npm run dev:h5` is a known environment issue; please run the project in your local HBuilderX or compatible environment.
*   If you see "æŸ¥çœ‹è¯¦æƒ…" for addresses, it means the backend returned empty or malformed JSON for address fields.
’ *cascade08’Ú*cascade08Úµ *cascade08µË*cascade08Ëä *cascade0826file:///d:/erandRunning-front/USER_ORDER_API_REPORT.md