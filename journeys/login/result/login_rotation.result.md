# Journey: Login - rotation keeps state

**Result: PASSED** (7/7 actions)

Device: emulator-5556, 1440x3120. Debug build of branch `dev` (21fa5a7). Run on 2026-12-28.
Setup: `adb shell pm clear com.companion.lol.app`, then launch (precondition).

## Results

### Action: Tap the "Email Address" field ✅
- **Commands**:
  - `adb shell input tap 720 1700`

### Action: Type "summoner@example.com" ✅
- **Commands**:
  - `adb shell input text "summoner@example.com"`

### Action: Verify that the "Continue" button is enabled ✅
- **Screenshot**: [login_rotation_1.png](../screenshots/login_rotation_1.png)

### Action: Rotate the device to landscape ✅
- **Commands**:
  - `adb shell wm user-rotation lock 1`
- **Comment**: `settings put system user_rotation 1` was tried first and did not rotate this emulator.

### Action: Verify that the app is on the login screen, the "Email Address" field contains "summoner@example.com" and the "Continue" button is enabled ✅
- **Screenshot**: [login_rotation_2.png](../screenshots/login_rotation_2.png)
- **Comment**: The keyboard closed on rotation.

### Action: Rotate the device to portrait ✅
- **Commands**:
  - `adb shell wm user-rotation lock 0`

### Action: Verify that the app is on the login screen, the "Email Address" field contains "summoner@example.com" and the "Continue" button is enabled ✅
- **Screenshot**: [login_rotation_3.png](../screenshots/login_rotation_3.png)

