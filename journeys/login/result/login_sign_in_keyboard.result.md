# Journey: Login - sign in with keyboard Done

**Result: PASSED** (4/4 actions)

Device: emulator-5556, 1440x3120. Debug build of branch `dev` (21fa5a7). Run on 2026-12-28.
Setup: `adb shell pm clear com.companion.lol.app`, then launch (precondition).

## Results

### Action: Tap the "Email Address" field ✅
- **Commands**:
  - `adb shell input tap 720 1700`

### Action: Type "summoner@example.com" ✅
- **Commands**:
  - `adb shell input text "summoner@example.com"`
- **Screenshot**: [login_sign_in_keyboard_1.png](../screenshots/login_sign_in_keyboard_1.png)

### Action: Press the Done key on the keyboard ✅
- **Commands**:
  - `adb shell input tap 1323 2823` (keyboard checkmark key)

### Action: Verify that the "Champions" screen is shown ✅
- **Screenshot**: [login_sign_in_keyboard_2.png](../screenshots/login_sign_in_keyboard_2.png)

