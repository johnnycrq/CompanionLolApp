# Journey: Login - email validation

**Result: PASSED** (10/10 actions)

Device: emulator-5556, 1440x3120. Debug build of branch `dev` (21fa5a7). Run on 2026-12-28.
Setup: `adb shell pm clear com.companion.lol.app`, then launch (precondition).

## Results

### Action: Verify that "Welcome", "Sign in to your account" and the "Email Address" field are visible, and that the "Continue" button is disabled ✅
- **Screenshot**: [login_validation_1.png](../screenshots/login_validation_1.png)

### Action: Tap the "Email Address" field ✅
- **Commands**:
  - `adb shell input tap 720 1700`

### Action: Type "summoner" ✅
- **Commands**:
  - `adb shell input text "summoner"`
- **Screenshot**: [login_validation_2.png](../screenshots/login_validation_2.png)

### Action: Verify that the "Continue" button is disabled ✅
- **Screenshot**: [login_validation_2.png](../screenshots/login_validation_2.png)

### Action: Press the Done key on the keyboard ✅
- **Commands**:
  - `adb shell input tap 1323 2823` (keyboard checkmark key)
- **Screenshot**: [login_validation_3.png](../screenshots/login_validation_3.png)

### Action: Verify that the app is still on the login screen ✅
- **Screenshot**: [login_validation_3.png](../screenshots/login_validation_3.png)
- **Comment**: The keyboard also stayed open.

### Action: Type "@example.com" at the end of the "Email Address" field ✅
- **Commands**:
  - `adb shell input text "@example.com"`

### Action: Verify that the "Continue" button is enabled ✅
- **Screenshot**: [login_validation_4.png](../screenshots/login_validation_4.png)

### Action: Delete the last 4 characters of the "Email Address" field ✅
- **Commands**:
  - `adb shell input keyevent 67 67 67 67`

### Action: Verify that the "Email Address" field contains "summoner@example" and the "Continue" button is disabled ✅
- **Screenshot**: [login_validation_5.png](../screenshots/login_validation_5.png)

