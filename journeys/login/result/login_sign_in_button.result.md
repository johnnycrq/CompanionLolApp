# Journey: Login - sign in with Continue button

**Result: PASSED** (5/5 actions)

Device: emulator-5556, 1440x3120. Debug build of branch `dev` (21fa5a7). Run on 2026-12-28.
Setup: `adb shell pm clear com.companion.lol.app`, then launch (precondition).

## Results

### Action: Tap the "Email Address" field ✅
- **Commands**:
  - `adb shell input tap 720 1700`

### Action: Type "summoner@example.com" ✅
- **Commands**:
  - `adb shell input text "summoner@example.com"`

### Action: Verify that the "Continue" button is visible above the keyboard and is enabled ✅
- **Screenshot**: [login_sign_in_button_1.png](../screenshots/login_sign_in_button_1.png)

### Action: Tap the "Continue" button ✅
- **Commands**:
  - `adb shell input tap 720 1860`

### Action: Verify that the "Champions" screen is shown ✅
- **Screenshot**: [login_sign_in_button_2.png](../screenshots/login_sign_in_button_2.png)

