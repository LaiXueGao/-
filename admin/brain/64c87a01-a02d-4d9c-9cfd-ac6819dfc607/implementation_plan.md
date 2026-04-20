# Desktop Application Packaging Plan

## Goal Description
Convert the existing `task0.html` web page into a standalone desktop application with a custom icon. This will allow the user to run the task card as a dedicated window outside of the browser.

## User Review Required
> [!NOTE]
> This process involves creating a `package.json` and installing `electron`. You will need Node.js installed on your system.
> The app will be launchable via `npm start`.

## Proposed Changes

### Configuration
#### [NEW] [package.json](file:///d:/taskhtml/package.json)
- Define project metadata.
- Add `electron` as a dev dependency.
- Add `start` script: `electron .`

### Application Logic
#### [NEW] [main.js](file:///d:/taskhtml/main.js)
- Create the main application window.
- Remove default menu for a clean "widget" look.
- Load `task0.html`.
- Handle window lifecycle events (close, activate).

### Assets
#### [NEW] [icon.png](file:///d:/taskhtml/icon.png)
- Use the generated icon for the application window.

## Verification Plan

### Automated Tests
- None (Visual verification required).

### Manual Verification
1. Run `npm install` in the `d:\taskhtml` directory.
2. Run `npm start`.
3. Verify:
    - A new window opens displaying the task card.
    - The window has the correct icon.
    - The interface looks and functions correctly (adding/deleting tasks).
