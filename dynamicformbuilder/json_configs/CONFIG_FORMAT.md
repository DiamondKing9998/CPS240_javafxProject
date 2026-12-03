# Form Config Format

Each `.json` file in this folder describes one form. When dynamic JSON loading is in place,
the app reads one of these files and builds its pages from it. Nothing in the form has to be
coded by hand.

> **Status:** the parser that reads these files isn't written yet. This document describes the
> format it is meant to accept, which matches the model classes in
> `src/main/java/com/dynamicformbuilder/` (`Form`, `FormPage`, `TextElement`, `NumberElement`,
> `ChoiceElement`). See `2025reefscape.json` for a complete example.

---

## Top level (the form)

```json
{
  "title": "2025 Reefscape Scouting",
  "description": "Match scouting form for the 2025 FRC game, Reefscape.",
  "pages": [ ... ]
}
```

| Key           | Type   | Required | Notes                                                    |
|---------------|--------|----------|----------------------------------------------------------|
| `title`       | string | no       | Shown at the top of every page. Defaults to `""`.        |
| `description` | string | no       | Shown under the page title on the first page only.       |
| `pages`       | array  | **yes**  | Must contain at least one page.                          |

## Pages

```json
{
  "title": "Prematch",
  "elements": [ ... ]
}
```

| Key        | Type   | Required | Notes                                              |
|------------|--------|----------|----------------------------------------------------|
| `title`    | string | no       | Page heading. Defaults to `""`.                    |
| `elements` | array  | no       | The fields on the page, shown in this order.       |

Pages appear in the order they're listed. The user moves between them with Next and Previous,
and the last page's button says Finish.

## Elements (fields)

Every element has these common keys:

| Key        | Type    | Required | Notes                                                              |
|------------|---------|----------|--------------------------------------------------------------------|
| `type`     | string  | **yes**  | One of `"text"`, `"number"`, `"choice"` (see below).               |
| `id`       | string  | **yes**  | Must not be blank, and must be **unique across the whole form**, not just the page. Answers are stored by this id. |
| `label`    | string  | no       | The text shown beside the field. Defaults to `""`.                 |
| `required` | boolean | no       | If `true`, the user can't leave the page while it's empty. Defaults to `false`. |

Because ids must be unique across the whole form, fields that repeat on different pages need a
prefix. For example, use `autonCoralScoredL1` and `teleopCoralScoredL1`, not `coralScoredL1` twice.

The supported types are described below.

### `text`: free-text entry

```json
{ "type": "text", "id": "scouterName", "label": "Scouter Name", "required": true, "placeholder": "Your name" }
```

| Key           | Type   | Required | Notes                                         |
|---------------|--------|----------|-----------------------------------------------|
| `placeholder` | string | no       | Grey hint text shown while the field is empty. |

Validation: a required text field fails only if it's empty or contains just whitespace.

### `number`: numeric entry

```json
{ "type": "number", "id": "matchNumber", "label": "Match Number", "required": true, "min": 1, "max": 200 }
```

| Key   | Type   | Required | Notes                                     |
|-------|--------|----------|-------------------------------------------|
| `min` | number | no       | Lowest allowed value (inclusive). Leave it out for no lower limit. |
| `max` | number | no       | Highest allowed value (inclusive). Leave it out for no upper limit. |

Rules:
- `min` must not be greater than `max`, or the form fails to load.
- Decimals are accepted. If you want whole numbers only, say so in the label for now.
- Validation error messages describe the range automatically (e.g. *"Enter a number from 1 to 200."*).

### `choice`: pick from a list

```json
{ "type": "choice", "id": "endgamePosition", "label": "Endgame Position", "required": true,
  "options": ["None", "Park", "Shallow", "Deep"], "multiple": false }
```

| Key        | Type             | Required | Notes                                                   |
|------------|------------------|----------|---------------------------------------------------------|
| `options`  | array of strings | yes*     | The choices offered. *An empty list leaves nothing to pick. |
| `multiple` | boolean          | no       | `false` (default): pick exactly one. `true`: pick any number. |

Rules:
- An answer is valid only if it is one of the listed `options`, so spelling and capitalization
  must match exactly.
- There is no separate checkbox/boolean type yet. For a yes/no question, use a single choice with
  `"options": ["Yes", "No"]`.

---

## Checklist before adding a new config

1. The file is valid JSON (no trailing commas, no comments, all keys in double quotes).
2. There is at least one page.
3. Every element has a `type` and a non-blank `id`.
4. No two elements anywhere in the file share an `id`.
5. Every `number` field has `min` ≤ `max`.
6. Every `choice` field has a non-empty `options` list.

A quick way to check that a file parses and its ids are unique (requires Python):

```
python -c "import json,sys; d=json.load(open(sys.argv[1])); ids=[e['id'] for p in d['pages'] for e in p['elements']]; print('ok' if len(ids)==len(set(ids)) else 'DUPLICATE IDS')" yourfile.json
```
