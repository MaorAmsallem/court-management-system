# Copilot Instructions for AI Agents

## Project Overview
This is a Java-based court management system. The codebase is organized by domain (model, control, view, utils, enums, exceptions, autopilot, test) and follows a modular, layered architecture. The system manages cases, people (judges, lawyers, accused), departments, and verdicts, with a GUI for user interaction.

## Key Directories
- `src/model/`: Domain models (e.g., `Case`, `Person`, `Judge`, `Lawyer`, `Verdict`, `Department`, `Appeal`, `Accused`).
- `src/control/`: Business logic and controllers (e.g., `Court`).
- `src/view/`: GUI components (e.g., `MainFrame`, `LoginFrame`, `SmartCaseManagementFrame`).
- `src/utils/`: Utility classes (e.g., `CSVExporter`, `UtilsMethods`, `MyFileLogWriter`).
- `src/enums/`: Enumerations for domain concepts (e.g., `Gender`, `Position`, `Status`, `Specialization`).
- `src/exceptions/`: Custom exceptions for domain-specific validation.
- `src/autopilot/`: Automation and document output utilities.
- `lib/`: External Java dependencies (Apache POI, Commons IO, Log4j, etc.).

## Build & Run
- **Compile:** Use your IDE (Eclipse recommended) or run `javac` with the `-cp` flag to include all jars in `lib/`.
- **Run:** Main entry point is likely in `view/Main.java` (class: `Main`).
- **Test:** No standard test framework detected; manual or custom test runners may be present in `test/` or as standalone Java files.
- **Serialization:** Data is persisted in `.ser` files (e.g., `Court.ser`).

## Patterns & Conventions
- **MVC Structure:** Models in `model/`, controllers in `control/`, views in `view/`.
- **Custom Exceptions:** All domain validation uses custom exceptions in `exceptions/`.
- **Enums:** All domain enums are in `enums/`.
- **Logging:** Likely uses `MyFileLogWriter` and/or Log4j (see `lib/`).
- **CSV/Excel Export:** Utilities in `utils/` and `autopilot/` handle data export.
- **No Maven/Gradle:** Dependencies are managed manually in `lib/`.

## Integration Points
- **External Libraries:** Apache POI for Excel, Commons IO/Collections/Compress, Log4j for logging.
- **Data Import/Export:** CSV and Excel via utilities; see `CSVExporter` and `AutoUtils`.
- **GUI:** Swing-based, with multiple frames/dialogs for user interaction.

## AI Agent Guidance
- When adding new features, follow the MVC separation and place files in the appropriate package.
- Use existing enums and exceptions for new domain logic.
- For new data exports, extend utilities in `utils/` or `autopilot/`.
- Reference `MainFrame` and `SmartCaseManagementFrame` for UI patterns.
- Always update serialization logic if new persistent fields are added.

## Example: Adding a New Person Type
1. Add model in `src/model/`.
2. Add enum if needed in `src/enums/`.
3. Update controller logic in `src/control/`.
4. Add GUI elements in `src/view/`.
5. Add validation and exceptions in `src/exceptions/`.

---
For questions about unclear conventions or missing documentation, ask for clarification or examples from the user.
