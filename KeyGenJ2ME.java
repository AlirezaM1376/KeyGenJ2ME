import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

/**
 * KeyGen J2ME - A simple J2ME key generator template.
 *
 * To make a keygen for an app:
 *   1. Edit the CONFIGURATION section.
 *   2. Replace the algorithm in generateKey() (last section of the file).
 *   3. Rename the class/file if you like (must match MIDlet-1 in the JAD).
 */
public class KeyGenJ2ME extends MIDlet implements CommandListener, ItemCommandListener{

    // =====================================================================
    // CONFIGURATION - edit this section for each app
    // =====================================================================

    private static final String APP_NAME  = "My App";
    private static final String AUTHOR    = "John Doe";
    private static final String ABOUT_URL = "https://example.com";

    /** What the activation code is based on, as shown to the user:
     *  "IMEI", "ID", "Serial", ... */
    private static final String ID_LABEL = "IMEI";

    /** true  = offer a "Generate" command that reads the phone's IMEI itself
     *          (use for apps that activate by IMEI).
     *  false = the user always types the ID by hand (custom-ID apps). */
    private static final boolean AUTO_DETECT_IMEI = true;

    /** Allowed length of the ID (set both the same for a fixed length). */
    private static final int ID_MIN_LENGTH = 15;
    private static final int ID_MAX_LENGTH = 15;

    /** true = digits only, false = any characters. */
    private static final boolean ID_DIGITS_ONLY = true;

    // =====================================================================
    // End of configuration
    // =====================================================================

    private static final String[] IMEI_PROPERTIES = new String[] {
        "phone.imei", "com.nokia.IMEI", "com.nokia.mid.imei", "com.lge.imei",
        "com.sonyericsson.imei", "IMEI", "com.motorola.IMEI",
        "com.samsung.imei", "com.siemens.imei"
    };

    private Display display;

    // Main screen
    private Form mainForm;
    private Command autogenCmd;   // null when AUTO_DETECT_IMEI is false
    private Command manualCmd;
    private Command aboutCmd;
    private Command exitCmd;

    // ID entry screen
    private Form idForm;
    private TextField idField;
    private Command generateCmd;
    private Command idBackCmd;

    // Result screen
    private Form resultForm;
    private StringItem resultIdItem;
    private TextField resultKeyField;
    private Command resultBackCmd;
	private StringItem copyButton;
    private Command copyCmd;
	
	// Copy screen (see showCopyBox)
    private TextBox copyBox;
    private Command copyBoxBackCmd;

    public KeyGenJ2ME() {
        display = Display.getDisplay(this);
        buildMainForm();
        buildIdForm();
        buildResultForm();
    }

    // ---------------------------------------------------------------
    // UI construction (done once, so pause/resume doesn't duplicate items)
    // ---------------------------------------------------------------

	/** Invisible space above and below the separator line (in pixels). */
	private static final int LINE_GAP = 12;

	/** An invisible blank row of the given height. */
	private static Spacer gap(int height) {
		Spacer s = new Spacer(1, height);
		s.setLayout(Item.LAYOUT_NEWLINE_BEFORE | Item.LAYOUT_NEWLINE_AFTER);
		return s;
	}
    
    private void buildMainForm() {
        if (AUTO_DETECT_IMEI) {
            autogenCmd = new Command("Generate", Command.SCREEN, 0);
            manualCmd  = new Command("Generate for " + ID_LABEL, Command.SCREEN, 1);
        } else {
            manualCmd  = new Command("Generate", Command.SCREEN, 1);
        }
        aboutCmd = new Command("About", Command.SCREEN, 2);
        exitCmd  = new Command("Exit", Command.EXIT, 3);

        mainForm = new Form(APP_NAME + " KeyGen");

        StringItem title = new StringItem(null, APP_NAME + " Key Generator");
        title.setLayout(Item.LAYOUT_CENTER);
        mainForm.append(title);
        mainForm.append(gap(LINE_GAP));
        mainForm.append(new HRule());
        mainForm.append(gap(LINE_GAP));

        String hint;
        if (AUTO_DETECT_IMEI) {
            hint = "Select \"Generate\" to generate the code automatically,"
                 + "\nor \"Generate for " + ID_LABEL + "\" to generate it for a specific "
                 + ID_LABEL + ".";
        } else {
            hint = "Select \"Generate\" then enter the " + ID_LABEL
                 + " to generate the code";
        }
        StringItem text = new StringItem(null, hint);
        text.setLayout(Item.LAYOUT_CENTER);
        mainForm.append(text);

        if (AUTO_DETECT_IMEI) {
            mainForm.addCommand(autogenCmd);
        }
        mainForm.addCommand(manualCmd);
        mainForm.addCommand(aboutCmd);
        mainForm.addCommand(exitCmd);
        mainForm.setCommandListener(this);
    }

    private void buildIdForm() {
        generateCmd = new Command("Generate", Command.OK, 0);
        idBackCmd   = new Command("Back", Command.BACK, 1);

        idForm = new Form("Generate for " + ID_LABEL);
        idField = new TextField("Enter the " + ID_LABEL + " (" + lengthRule() + "):",
                                "", ID_MAX_LENGTH,
                                ID_DIGITS_ONLY ? TextField.NUMERIC : TextField.ANY);
        idForm.append(idField);

        idForm.addCommand(generateCmd);
        idForm.addCommand(idBackCmd);
        idForm.setCommandListener(this);
    }

    private void buildResultForm() {
        resultBackCmd = new Command("Back", Command.BACK, 0);

        resultForm = new Form("Activation code");
        resultIdItem = new StringItem(ID_LABEL + ":", "");
        resultIdItem.setLayout(Item.LAYOUT_NEWLINE_AFTER);
        // UNEDITABLE field lets the user select/copy the code on many phones
        resultKeyField = new TextField("Code:", "", 64,
                                       TextField.ANY | TextField.UNEDITABLE);
		
		resultForm.append(resultIdItem);
        resultForm.append(resultKeyField);

		// "Copy code" button right after the code field
        copyCmd = new Command("Copy code", Command.ITEM, 0);
		copyButton = new StringItem(null, "Copy (open in editor)", Item.BUTTON);
        copyButton.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_BEFORE);
        copyButton.setDefaultCommand(copyCmd);
        copyButton.setItemCommandListener(this);
        resultForm.append(copyButton);
		
        resultForm.addCommand(resultBackCmd);
        resultForm.setCommandListener(this);
		
		copyBoxBackCmd = new Command("Back", Command.BACK, 0);
    }

    // ---------------------------------------------------------------
    // MIDlet lifecycle
    // ---------------------------------------------------------------

    public void startApp() {
        // Only set the main form on first start; keep whatever screen was
        // showing when resuming from pause.
        if (display.getCurrent() == null) {
            display.setCurrent(mainForm);
        }
    }

    public void pauseApp() {}

    public void destroyApp(boolean unconditional) {}

    // ---------------------------------------------------------------
    // Command handling
    // ---------------------------------------------------------------

    public void commandAction(Command c, Displayable d) {
        if (d == mainForm) {
            if (c == exitCmd) {
                destroyApp(true);
                notifyDestroyed();
            } else if (c == aboutCmd) {
                showAlert("About",
                    "Key Generator for " + APP_NAME + " \nby " + AUTHOR
                    + "\nKeyGen J2ME:\n" + ABOUT_URL,
                    AlertType.INFO, mainForm);
            } else if (c == autogenCmd) {
                handleAutoGenerate();
            } else if (c == manualCmd) {
                idField.setString("");
                display.setCurrent(idForm);
            }
        } else if (d == idForm) {
            if (c == idBackCmd) {
                display.setCurrent(mainForm);
            } else if (c == generateCmd) {
                handleManualGenerate();
            }
        } else if (d == resultForm) {
            if (c == resultBackCmd) {
                display.setCurrent(mainForm);
            }
        } else if (d == copyBox) {
            if (c == copyBoxBackCmd) {
                display.setCurrent(resultForm);
            }
        }
    }

    /** Handles the "Copy code" button. */
    public void commandAction(Command c, Item item) {
        if (c == copyCmd) {
            showCopyBox(resultKeyField.getString());
        }
    }

    /**
     * Standard MIDP has no clipboard API, so a phone-independent
     * "copy to clipboard" isn't possible from a MIDlet. Instead, show the
     * code in a plain editable text box, where the phone's own
     * Options > Copy / Select all menu works.
     */
    private void showCopyBox(String code) {
        copyBox = new TextBox("Copy code", code, 64, TextField.ANY);
        copyBox.addCommand(copyBoxBackCmd);
        copyBox.setCommandListener(this);
        display.setCurrent(copyBox);
    }
	
    private void handleAutoGenerate() {
        String id = detectImei();
        if (id == null || !isValidId(id)) {
            // Warn, then take the user straight to manual entry
            showAlert("Warning",
                "Could not detect the " + ID_LABEL + ".\nPlease enter it manually.",
                AlertType.WARNING, idForm);
        } else {
            showResult(id);
        }
    }

    private void handleManualGenerate() {
        String id = idField.getString().trim();
        if (!isValidId(id)) {
            showAlert("Invalid " + ID_LABEL,
                ID_LABEL + " must be " + lengthRule() + ".",
                AlertType.ERROR, idForm);
            return;
        }
        showResult(id);
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private String detectImei() {
        for (int i = 0; i < IMEI_PROPERTIES.length; i++) {
            String v = System.getProperty(IMEI_PROPERTIES[i]);
            if (v != null && v.trim().length() > 0) {
                return v.trim();
            }
        }
        return null;
    }

    private boolean isValidId(String s) {
        if (s == null || s.length() < ID_MIN_LENGTH || s.length() > ID_MAX_LENGTH) {
            return false;
        }
        if (ID_DIGITS_ONLY) {
            for (int i = 0; i < s.length(); i++) {
                if (!Character.isDigit(s.charAt(i))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Human-readable length rule, e.g. "15 digits" or "6-12 characters". */
    private String lengthRule() {
        String unit = ID_DIGITS_ONLY ? "digits" : "characters";
        if (ID_MIN_LENGTH == ID_MAX_LENGTH) {
            return ID_MAX_LENGTH + " " + unit;
        }
        return ID_MIN_LENGTH + "-" + ID_MAX_LENGTH + " " + unit;
    }

    private void showResult(String id) {
        String key = generateKey(id);
        resultIdItem.setText(id);
        resultKeyField.setString(key);
        display.setCurrent(resultForm);
    }

    /** Shows an alert, then goes to 'next' when it is dismissed. */
    private void showAlert(String title, String msg, AlertType type, Displayable next) {
        Alert a = new Alert(title, msg, null, type);
        a.setTimeout(Alert.FOREVER);
        display.setCurrent(a, next);
    }

    /** Full-width horizontal separator line. */
    private static class HRule extends CustomItem {
        private static final int HEIGHT = 1;
        private final int prefWidth;

        HRule() {
            super(null);
            setLayout(Item.LAYOUT_EXPAND | Item.LAYOUT_NEWLINE_BEFORE
                      | Item.LAYOUT_NEWLINE_AFTER);
            prefWidth = screenWidth();
        }

        /** Some phones ignore LAYOUT_EXPAND, so ask for the full width. */
        private static int screenWidth() {
            try {
                Canvas c = new Canvas() {
                    protected void paint(Graphics g) {}
                };
                int w = c.getWidth();
                return w > 0 ? w : 128;
            } catch (Throwable t) {
                return 128;
            }
        }

        protected int getMinContentWidth()            { return 10; }
        protected int getMinContentHeight()           { return HEIGHT; }
        protected int getPrefContentWidth(int height) { return prefWidth; }
        protected int getPrefContentHeight(int width) { return HEIGHT; }

        protected void paint(Graphics g, int w, int h) {
            g.setColor(0x808080);
            int y = h / 2;
            g.drawLine(0, y, w, y);
        }
    }

    // =====================================================================
    // ACTIVATION LOGIC - replace this section for each app
    // =====================================================================

    /**
     * Turns the ID (IMEI or custom) into the activation code.
     * 'id' has already been validated against the CONFIGURATION rules
     * (length, digits only), so it is safe to index it directly.
     *
     * Example: sum of the IMEI digits
     */
	private String generateKey(String id) {
		// example: the code is the sum of the IMEI digits
		int sum = 0;
		for (int i = 0; i < id.length(); i++) {
			sum += id.charAt(i) - '0';
		}
		return Integer.toString(sum);
	}

}