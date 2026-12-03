# DynamicFormBuilder

CPS240 Group Project - Dynamic Form Generator and QR Exporter

Dynamic Form Builder is a JavaFX desktop app that builds a multi-page data-entry form from a JSON config file, checks the answers, and exports them as a QR code. Nothing in a form is hard-coded: the JSON file sets the pages, the fields, which fields are required, and the allowed values.

Our test case is robotics match scouting. A scout picks a game's config (for example `2025reefscape.json`), fills in one match, reviews the answers in a summary table, and shows a QR code that another device can scan to collect the data.

The app is a Java 25 desktop app built with **JavaFX 21** and **Maven**. It uses **ZXing** to make the QR codes. The config format is described in [dynamicformbuilder/json_configs/CONFIG_FORMAT.md](dynamicformbuilder/json_configs/CONFIG_FORMAT.md).

## Running the application

You need JDK 25 installed. Maven does not need to be installed; the project includes the Maven wrapper.

1. Download or clone the project and open a terminal in the `CPS240_javafxProject` folder (the one that contains `pom.xml`).
2. Run `mvnw.cmd clean javafx:run` on Windows, or `./mvnw clean javafx:run` on macOS or Linux. The first run downloads JavaFX and the other libraries, so it can take a minute.
3. The **SETUP** window opens. Keep the terminal open: if something goes wrong, the error details are printed there.

Always start the app from that folder. It looks for form configs in `dynamicformbuilder/json_configs/` and saves QR codes to `dynamicformbuilder/qr_codes/`, both relative to where you launched it.

**Typical flow:** Setup (pick a config, click **Load JSON**) → form pages (**Next** / **Previous**, **Finish** on the last page) → Data Confirmation (review the table, click **View QR Code**) → QR Code (click **Scout Next Match** to start over).

## Peer testing guide

### Features to test

- **Loading a form from JSON:** pick a config on the Setup page and the form is built from it.
- **Page navigation:** move forward and back through the pages without losing answers.
- **Field types:** text boxes, number boxes, single-choice dropdowns, and multi-choice checkboxes.
- **Input validation:** required fields and number ranges are checked before you can leave a page.
- **Data confirmation:** a summary table of every answer before export.
- **QR code export:** the answers are turned into a QR code image that is shown on screen and saved to disk.
- **Starting over:** clearing the data to fill in the next form.

### Testing instructions and expected results

Use `2025reefscape.json` for most tests; it has 4 pages (Prematch, Autonomous, Teleop, Endgame). The **Settings** and **+ Add JSON** buttons on the Setup page are not built yet, so they do nothing when clicked.

| # | Feature | Testing instructions | Expected results |
| --- | --- | --- | --- |
| 1 | Load a form | On Setup, pick `2025reefscape.json` from the dropdown and click **Load JSON**. | The form opens on "Prematch" with the title "2025 Reefscape Scouting", a short description, and "Page 1 of 4". **Previous** is greyed out. The window title shows the file name. |
| 2 | No config chosen | Restart the app and click **Load JSON** without picking a file. | The built-in "Sample Scouting Form" opens (3 pages: Match Info, Autonomous, Notes). |
| 3 | Empty config file | Pick `2024crescendo.json` (an empty placeholder) and click **Load JSON**. | The app does not crash; it opens the Sample Scouting Form instead. |
| 4 | Required field | On Prematch, leave **Scouter Name** empty, fill the rest, and click **Next**. | You stay on the page. "This field is required." appears under Scouter Name and the page scrolls to it. |
| 5 | Blank-looking input | Type only spaces into **Scouter Name** and click **Next**. | Treated as empty: same "This field is required." message. |
| 6 | Number out of range | Enter `500` (then `0`) in **Match Number** and click **Next**. | "Enter a number from 1 to 200." appears and you stay on the page. |
| 7 | Letters in a number box | Try typing `abc` or `12a` into **Team Number**. | Letters cannot be typed; only digits, one `-` and one `.` are accepted. |
| 8 | Incomplete number | Enter just `-` or `.` in **Match Number** and click **Next**. | Rejected with the range message from test 6. |
| 9 | Decimal number | Enter `12.5` in **Match Number** and click **Next**. | Accepted (decimals are allowed in this version). |
| 10 | Dropdown choice | Leave **Starting Color and Position** unselected and click **Next**; then pick `red2`. | Unselected: "This field is required." After picking: the error clears and **Next** works. |
| 11 | Fixing errors | Cause errors on two fields, fix both, and click **Next**. | All error messages disappear and the next page opens. |
| 12 | Optional fields | On Autonomous, leave every field blank and click **Next**. | The page is allowed; optional fields may be empty. |
| 13 | Previous keeps answers | Fill a few fields on page 2, click **Previous**, then **Next**. | Answers on both pages are still filled in as you left them. |
| 14 | Multi-choice checkboxes | Using the Sample Scouting Form (test 2), tick two boxes under **Autonomous Actions** and finish the form. | Both choices appear in the confirmation table, separated by a comma. |
| 15 | Finish | On the last page the button reads **Finish**. Click it. | The DATA CONFIRMATION page lists every field label with its answer; blank optional fields show an empty value. |
| 16 | Back to Setup | On Data Confirmation, click **Setup**. | You return to the Setup page. |
| 17 | QR code export | Complete a form, then click **View QR Code** on Data Confirmation. | A QR code appears on screen, and a PNG named like `qrcode_M12_red2.png` is saved in `dynamicformbuilder/qr_codes/`. Scanning it with a phone shows the answers. |
| 18 | Next form | On the QR Code page, click **Scout Next Match**. | You return to Setup and a new form starts empty. |
| 19 | Clear saved QR codes | On the QR Code page, click **Clear QR Codes Internal Directory**. | All PNGs in `dynamicformbuilder/qr_codes/` are deleted; the app keeps running. |
| 20 | Explore | Try anything else: odd input, fast clicking, very long text, a config file you edit yourself. | No crashes. Report anything confusing or unexpected. |

### Reporting feedback

For each problem, tell us three things:

1. **What you did:** the steps, the config file, and the exact values you typed.
2. **What you expected** to happen.
3. **What actually happened**, including any error text in the terminal window.

Suggestions are just as welcome as bugs: labels or buttons that were confusing, steps that felt slow, or features you expected to find.
