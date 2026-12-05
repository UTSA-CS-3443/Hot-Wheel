# Hot-Wheel
Players race against a 5-minute run timer to spin a wheel, hit revenue milestones to earn Prestige Points, and invest in both run-based and permanent upgrades to maximize payouts.

## Authors

* **Marcelo Montes**
* **RJ Gamara**
* **Jacob Hatcher**
* **Isaiah Limon**

## Features

* **Game Wheel:**
* **Timed Runs & Prestige Challenges:** Each run lasts 300 seconds with a timer around and on the wheel. Earning revenue completes challenge milestones and awards Prestige Points.
* **High Roller Shop:** Spend in-game money to on temporary upgrades that scale in cost with each level.
  * *Additive Money Bonus* - Adds flat bonus money to payouts
  * *Multiplicative Money Bonus* - Multiplies money earned from spins
  * *Wheel Segment Size* - Expands a chosen wheel segment, increasing its landing odds and visual size
  * *Wheel Cooldown Decrease* - Reduces wheel spin duration
* **Prestige Shop:** Spend earned Prestige Points on permanent versions of each upgrade that persist through all runs on a save file
* **Save File System:** 3 independent save slots with stat previews and an option to delete. Temporary upgrades reset when timer ends and Prestige upgrades persist 

## Tech Stack and Structure
**Java 17** - **JavaFX** - **Maven**

```text
Hot-Wheel/
|── saves/                    # Runtime save slot files (slot1.txt, slot2.txt, slot3.txt)
├── src/main/
│   ├── java/edu/utsa/cs3443/hotwheel/
│   │   ├── controller/       # GameController, ShopController, SaveController, StartController, TutorialController
│   │   ├── manager/          # GameManager, GameState, SaveFileManager, SceneManager
│   │   └── model/            # Wheel, WheelSegment, Upgrade, UpgradeType, Challenge
│   └── resources/edu/utsa/cs3443/hotwheel/
│       └── view/             # JavaFX FXML layouts and CSS stylesheets
└── pom.xml                   # Maven dependencies and JavaFX build plugins
```

## Getting Started
### Prerequisites
  * JDK 17 or higher
  * Maven
  * Internet access on the first build to download Maven and project dependencies
  * A desktop environment capable of displaying JavaFX windows

No additional JavaFX SDK, database, account, or special data files are required when launching with Maven. The application creates its local save directory automatically. Internet access is not required for gameplay once dependencies are available.

## Running the Application
### Option 1. Maven Wrapper
1. Clone the team repository or download and extract its ZIP file

```
git clone https://github.com/UTSA-CS-3443/Hot-Wheel.git
cd Hot-Wheel
```
Access to the course repository is required if cloning directly
2. Verify that Java is installed and `JAVA_HOME` points to your JDK.

```
java --version

```
3. From the project root (the folder containing pom.xml), run the appropriate commmand:
### **Windows(Powershell):**
```
.\mvnw.cmd clean javafx:run

```
### **MacOS/Linux:**
```
bash ./mvnw clean javafx:run

```
If Maven is already installed, `mvn clean javafx:run` can also be used

4. The Hot-Wheel start screen should open. Select **Start Game** or **Tutorial.**

### Option 2: IntelliJ IDEA
1. Open the cloned project folder in IntelliJ IDEA.
2. Import 'pom.xml' as a Maven project if prompted.
3. Under **File > Project Structure > Project**, select JDK 17 or later (JDK 21 recommended).
4. Reload the Maven project to download its dependencies.
5. In the Maven tool window, expand Plugins > javafx and run `javafx:run`. Alternatively, use the Maven Wrapper command in IntelliJ's terminal.
6. Ensure the working directory is the project root so save files are created in the correct location.

## **The application entry point is** `edu.utsa.cs3443.hotwheel.view.GameStartApp`

## UML Diagram
The project's UML diagram illustrates the application classes, MVC architecture, and relationships.
  This can be found in the "final_UML" folder.

## Known Issues and Future Improvements
* Challenge progress and difficulty level are not currently saved when leaving and resuming a run. Earned prestige points are saved.
* Challenges currently use revenue milestones rather than separate timed objectives. Timed challenges, improved high-level difficulty scaling, and a dedicated challenge progress display are potential future improvements. The tutorial's reference to 30-second challenges does not reflect the current implementation.
* Older save files that predate individual segment tracking cannot restore their original segment selections. Those legacy segment upgrades are assigned to Platinum for backward compatibility.
* Closing the window directly may lose progress since the most recent save event. Use Back to Saves before exiting.
* Wheel Multiplier stat incorrectly displayed in stats screen for save files.
