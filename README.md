# KeyGen J2ME

A simple, single-file, reusable key generator template for J2ME phones.

Edit a short configuration block, drop in your own activation algorithm, and you have a keygen that runs on the phone itself. It works with activation codes based on the phone's **IMEI** or on any **custom ID**.

## Features

- **Single source file.** Everything lives in `KeyGenJ2ME.java`.
- **IMEI or custom ID.** Auto-detect the IMEI, or have the user type an ID by hand.
- **Configurable validation.** Set the ID length (fixed or a range) and digits-only or any characters.
- **Clean flow.** Main screen, ID entry, result screen, and an About dialog.
- **Result screen.** Shows the ID and the generated code, plus a "Copy code" helper (see [Copying the code](#copying-the-code)).
- **No special APIs.** Standard MIDP 2.0 only.

## Why?

In short: **Simplicity and high accessibility**. J2ME midlets runs on almost any device; furthermore, you don’t need a full-blown development environment to build this MIDlet—you can easily build it right on your Android phone, or even on your J2ME-enabled retro mobile.

## Screens

| Screen | What it does |
| --- | --- |
| Main | Title, separator line, short instructions. Commands: Generate, Generate for ID, About, Exit |
| ID entry | Text field for the ID, with length and digit validation |
| Result | Shows the ID and the activation code, with a button to open the code for copying |

If auto-detection is enabled and the IMEI can't be read (or fails the validation rules), the user gets a warning and is taken to manual entry.

## Quick start

1. Open `KeyGenJ2ME.java`.
2. Edit the **CONFIGURATION** section at the top.
3. Replace the algorithm in `generateKey()` at the bottom of the file.
4. Build and package it as a normal MIDlet.

### Configuration

```java
private static final String APP_NAME  = "my app";
private static final String AUTHOR    = "Your Name";
private static final String ABOUT_URL = "https://example.com";

private static final String ID_LABEL = "IMEI";        // "IMEI", "ID", "Serial", ...
private static final boolean AUTO_DETECT_IMEI = true;  // false for custom-ID apps

private static final int ID_MIN_LENGTH = 15;
private static final int ID_MAX_LENGTH = 15;
private static final boolean ID_DIGITS_ONLY = true;
```

| Setting | Meaning |
| --- | --- |
| `APP_NAME` | Name of the app the keygen is for. Used in titles and the About text |
| `AUTHOR` | Shown in the About dialog |
| `ABOUT_URL` | Shown in the About dialog |
| `ID_LABEL` | What the code is based on, as shown to the user |
| `AUTO_DETECT_IMEI` | `true` adds an auto "Generate" command that reads the phone's IMEI. `false` means the user always types the ID |
| `ID_MIN_LENGTH` / `ID_MAX_LENGTH` | Allowed ID length. Use the same value for a fixed length |
| `ID_DIGITS_ONLY` | `true` for a numeric keypad and digit-only validation, `false` for any characters |

The validation messages and field labels update automatically, for example "15 digits" or "6-12 characters".

### Writing your algorithm

Put your logic in `generateKey(String id)`. The ID has already been validated against the configuration rules, so you can index it directly.

```java
private String generateKey(String id) {
    // example: sum of the characters, reduced to 5 digits
    int sum = 0;
    for (int i = 0; i < id.length(); i++) {
        sum += id.charAt(i);
    }
    return Integer.toString(sum % 100000);
}
```

For a non-numeric ID, set `ID_DIGITS_ONLY = false`.

## Copying the code

Standard MIDP has no clipboard API, so a MIDlet can't copy text directly in a way that works on every phone. The result screen has a button that opens the code in a normal editable text box, where the phone's own copy menu (for example Options > Copy or Select all) can be used.

## Compatibility notes

- **IMEI auto-detection** depends on the phone. The app tries a list of known system properties used by Nokia, LG, Sony Ericsson, Motorola, Samsung and Siemens. If none returns a value, the user is asked to enter the IMEI manually.
- **Separator line.** Some phones ignore the "expand" layout flag, so the line asks for the full screen width explicitly. The space around it comes from invisible spacer items, so the gap can be adjusted with `LINE_GAP`.
- Each phone adds its own spacing around items, so exact pixel gaps vary slightly between devices.


## License

MIT; See [`LICENSE`](LICENSE)
