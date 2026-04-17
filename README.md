# 📂 File Organizer

A desktop application that keeps your folders tidy by automatically moving files to their designated places based on their extensions.

Built with **Java 23** and **JavaFX 23**.

##  What it does
- **Automatic Sorting**: Drop a file into a folder, and it instantly moves to its target (e.g., `.jpg` -> `/Photos`).
- **Real-time Monitoring**: Uses Java's `WatchService` to react to new files immediately.
- **Smart Conflicts**: If a file with the same name already exists, it renames the new one (e.g., `invoice (1).pdf`).
- **Custom Rules**: All sorting rules are saved in a `rules.json` file, so they survive a restart.
- **Standalone Installer**: The application comes with a Windows installer that includes its own Java Runtime — no need to install Java manually.

##  Technical Details
I focused on making the logic reliable and easy to follow:
- **File I/O**: Efficient file handling using Java NIO.
- **JSON**: Rules are managed via Jackson library.
- **Logging**: SLF4J and Logback for tracking what happens to files.
- **Reliability**: Includes a suite of **JUnit 5 tests** to handle edge cases like duplicate names or files without extensions.

##  How to Run

### For Users (Recommended)
1. Go to the [Releases](https://github.com/gabin0918/FileOrganizer/releases) page.
2. Download and run `FileOrganizer-1.0.exe`.
3. Follow the installation wizard to add the app to your Start Menu and Desktop.

### For Developers
If you want to play with the code:
1. Clone the repo: `git clone https://github.com/gabin0918/FileOrganizer.git`
2. Build with Maven: `mvn clean package`
3. Run the app: `mvn javafx:run`

##  Tests
To run the logic tests:
```bash
mvn test