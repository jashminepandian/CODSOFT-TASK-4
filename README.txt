
# Java Window Notification Demo (Task 4)

This is a **from-scratch** example showing two ways to notify the user in Java:

1) **Swing popup window** (cross‑platform) with title, message, icon, and action buttons.
2) **SystemTray balloon** (native OS notification) if supported by your OS/Desktop Environment.

## Files
- `NotificationDemo.java` — single Java file to compile and run
- `icon.png` — a simple bell icon (optional; you can pick any image from the app)

## Requirements
- Java 11+ (works with Java 17 as well). Check with:
  - `java -version`
  - `javac -version`

## Compile & Run
```bash
# 1) Open Terminal / Command Prompt in this folder:
cd java-notification-demo

# 2) Compile
javac NotificationDemo.java

# 3) Run
java NotificationDemo
```

### Notes
- If `SystemTray` is not supported on your OS, use the Swing popup (it always works).
- You can customize fonts/colors in code (see `NotificationWindow` class).

## Demo Script (for your video)
1. Open the app window.
2. Change the **Title** and **Message**.
3. Click **Choose Image/Icon…** and select `icon.png`.
4. Click **Show Swing Notification** — show buttons, click **Open** / **Dismiss**.
5. Click **Show SystemTray Notification** — if available, show native balloon.
6. Demonstrate error handling: click **Test Exception Handling** and show error dialog.
7. Conclude by mentioning cross‑platform testing (Windows/macOS/Linux).

## YouTube Upload (Unlisted)
1. Go to **studio.youtube.com** → **Create** → **Upload videos**.
2. Select your recording, fill in **Title** (e.g., *Task 4 — Java Notification Demo*).
3. Set **Audience** → “No, it’s not made for kids” (if applicable).
4. On **Visibility**, choose **Unlisted**.
5. Click **Save** and submit the **Unlisted link** as your assignment URL.
