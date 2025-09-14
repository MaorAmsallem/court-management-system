# Court Management System

A comprehensive Java-based court management system for handling legal cases, personnel, and administrative tasks.

## 🏛️ Features

- **Case Management**: Create, track, and manage legal cases with full lifecycle support
- **Personnel Management**: Handle judges, lawyers, and accused persons with role-based access
- **Department Organization**: Organize court departments by specialization
- **Verdict Processing**: Record and manage case verdicts and appeals
- **Document Export**: Export case data to Excel and CSV formats
- **User Authentication**: Secure login system with role-based permissions
- **Data Persistence**: Automatic data serialization for system state preservation

## 🏗️ Architecture

The system follows a clean MVC (Model-View-Controller) architecture:

```
src/
├── model/          # Domain models (Case, Person, Judge, Lawyer, etc.)
├── control/        # Business logic and controllers
├── view/           # GUI components (Swing-based)
├── utils/          # Utility classes and helpers
├── enums/          # Domain enumerations
├── exceptions/     # Custom exception classes
├── autopilot/      # Automation and export utilities
└── test/           # Test files
```

## 🛠️ Technology Stack

- **Java 17** - Core programming language
- **Swing** - GUI framework
- **Apache POI** - Excel document processing
- **Commons IO/Collections** - Utility libraries
- **Log4j** - Logging framework
- **Custom Serialization** - Data persistence

## 📋 Prerequisites

- Java 17 or higher
- IDE with Java support (Eclipse recommended, VS Code supported)

## 🚀 Getting Started

### Installation

1. Clone the repository:
```bash
git clone <your-repo-url>
cd court-management-system
```

2. Open the project in your preferred IDE:
   - **Eclipse**: Import as existing project
   - **VS Code**: Open folder (Java extension required)

3. Ensure all dependencies in `lib/` folder are included in classpath

### Running the Application

#### From IDE:
- Run `view.Main` class as the main entry point
- Or run `view.LoginFrame` for direct login access

#### From Command Line:
```bash
# Compile (from project root)
javac -cp "lib/*" -d bin src/**/*.java

# Run
java -cp "bin:lib/*" view.Main
```

## 🎯 Usage

1. **Login**: Start with the login screen to authenticate
2. **Dashboard**: Access the main management interface
3. **Case Management**: Create and track legal cases
4. **Personnel**: Manage judges, lawyers, and other personnel
5. **Reports**: Export data using built-in utilities

## 📁 Project Structure

- `src/` - Source code organized by domain
- `bin/` - Compiled Java classes
- `lib/` - External JAR dependencies
- `.vscode/` - VS Code configuration
- `.settings/` - Eclipse configuration files

## 🔧 Configuration

The system uses:
- UTF-8 encoding for international character support
- Java module system for clean dependencies
- Automatic serialization for data persistence
- Configurable logging through Log4j

## 🤝 Contributing

1. Follow the existing MVC architecture
2. Place new files in appropriate packages
3. Use existing enums and exceptions for consistency
4. Update serialization logic for new persistent fields
5. Follow Java naming conventions

## 📝 Development Notes

- **Data Format**: Uses `.ser` files for object serialization
- **Export Formats**: Supports CSV and Excel export
- **GUI Framework**: Swing-based with multiple frames
- **Validation**: Custom exception handling for domain logic
- **Dependencies**: Manually managed in `lib/` folder

## 🐛 Known Issues

- No automated test framework currently implemented
- Manual dependency management (no Maven/Gradle)
- GUI is desktop-only (no web interface)

## 📄 License

This project is developed for educational purposes.

## 🔒 Security

- No hardcoded credentials in source code
- Path-independent configuration
- Role-based access control implemented