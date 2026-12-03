package edu.utsa.cs3443.hotwheel.manager;

import edu.utsa.cs3443.hotwheel.model.Upgrade;
import edu.utsa.cs3443.hotwheel.model.UpgradeType;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.HashMap;

public class SaveFileManager {
    private static final String SAVE_DIR = "saves/";
    private final Map<UpgradeType, Integer> loadedMoneyUpgradeLevels = new EnumMap<>(UpgradeType.class);
    private final Map<UpgradeType, Integer> loadedPrestigeUpgradeLevels = new EnumMap<>(UpgradeType.class);
    private final Map<String, Integer> loadedMoneySegmentCounts = new HashMap<>();
    private final Map<String, Integer> loadedPrestigeSegmentCounts = new HashMap<>();
    public SaveFileManager() {
        File directory = new File(SAVE_DIR);
        if (!directory.exists()) {
            directory.mkdir();
        }
    }

    public Map<UpgradeType, Integer> getLoadedMoneyUpgradeLevels() {
        return new EnumMap<>(loadedMoneyUpgradeLevels);
    }
    public Map<UpgradeType, Integer> getLoadedPrestigeUpgradeLevels() { return new EnumMap<>(loadedPrestigeUpgradeLevels); }
    public Map<String, Integer> getLoadedMoneySegmentCounts() {return new HashMap<>(loadedMoneySegmentCounts);}
    public Map<String, Integer> getLoadedPrestigeSegmentCounts() {return new HashMap<>(loadedPrestigeSegmentCounts);}

    public void saveGame(int slotNumber, GameState gameState) {

        saveGame(
                slotNumber,
                gameState,
                gameState.getTimeRemaining() > 0
                        ? gameState.getMoneyUpgrades()
                        : null,
                gameState.getPrestigeUpgrades()
        );
    }

    public void saveGame(int slotNumber,
                         GameState gameState,
                         List<Upgrade> moneyUpgrades,
                         List<Upgrade> prestigeUpgrades) {

        try (FileWriter writer = new FileWriter(
                SAVE_DIR + "slot" + slotNumber + ".txt")) {

            writer.write("Money:" + gameState.getMoney() + "\n");

            writer.write("Prestige:"
                    + gameState.getPrestigePoints() + "\n");

            writer.write("TimeRemaining:"
                    + gameState.getTimeRemaining() + "\n");

            writeUpgrades(
                    writer,
                    moneyUpgrades,
                    "Upgrade",
                    "MoneySegmentUpgrade"
            );

            writeUpgrades(
                    writer,
                    prestigeUpgrades,
                    "PrestigeUpgrade",
                    "PrestigeSegmentUpgrade"
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadGame(int slotNumber, GameState gameState) {
        loadedMoneyUpgradeLevels.clear();
        loadedPrestigeUpgradeLevels.clear();
        loadedMoneySegmentCounts.clear();
        loadedPrestigeSegmentCounts.clear();
        File file = new File(SAVE_DIR + "slot" + slotNumber + ".txt");
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.startsWith("Money:")) {
                    gameState.setMoney(Double.parseDouble(line.substring("Money:".length())));
                } else if (line.startsWith("Prestige:")) {
                    gameState.setPrestigePoints(Integer.parseInt(line.substring("Prestige:".length())));
                } else if (line.startsWith("TimeRemaining:")) {
                    double timeRemaining = Double.parseDouble(line.substring("TimeRemaining:".length()));
                    gameState.setTimeRemaining(Math.max(0.0, timeRemaining));
                } else if (line.startsWith("Upgrade:")) {
                    parseUpgradeLine(line, loadedMoneyUpgradeLevels);
                } else if(line.startsWith("PrestigeUpgrade:")) {
                    parseUpgradeLine(line, loadedPrestigeUpgradeLevels);
                } else if (line.startsWith("MoneySegmentUpgrade:")) {
                    parseSegmentLine(line, loadedMoneySegmentCounts);
                } else if (line.startsWith("PrestigeSegmentUpgrade:")) {
                    parseSegmentLine(line, loadedPrestigeSegmentCounts);
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Created separate line parser to debloat loadGame()
    private void parseUpgradeLine(String line, Map<UpgradeType, Integer> targetMap) {
        String[] parts = line.split(":");
        if(parts.length == 3) {
            try {
                UpgradeType type = UpgradeType.valueOf(parts[1]);
                int level = Math.max(1, Integer.parseInt(parts[2]));
                targetMap.put(type, level);
            } catch (IllegalArgumentException ignored) {
                // Skip unrecognized upgrade entries cleanly
            }
        }
    }
    //Similar to parseUpgradeLine but with segments not upgrades
    private void parseSegmentLine(String line,
                                  Map<String, Integer> targetMap) {

        String[] parts = line.split(":");

        if (parts.length == 3) {

            try {
                String segmentLabel = parts[1];
                int count = Integer.parseInt(parts[2]);

                if (!segmentLabel.isBlank() && count > 0) {
                    targetMap.put(segmentLabel, count);
                }

            } catch (IllegalArgumentException ignored) {
                // Skip invalid segment entries
            }
        }
    }

    public void deleteSave(int slotNumber) {
        File file = new File(SAVE_DIR + "slot" + slotNumber + ".txt");
        if (file.exists()) {
            file.delete();
        }
    }

    public boolean saveExists(int slotNumber) {
        File file = new File(SAVE_DIR + "slot" + slotNumber + ".txt");
        return file.exists();
    }
    //Helper function to reduce code bloat in saveGame()
    private void writeUpgrades(FileWriter writer,
                               List<Upgrade> upgrades,
                               String upgradePrefix,
                               String segmentPrefix) throws IOException {

        if (upgrades == null) {
            return;
        }

        for (Upgrade upgrade : upgrades) {

            if (upgrade == null || upgrade.getType() == null) {
                continue;
            }

            writer.write(upgradePrefix + ":"
                    + upgrade.getType().name() + ":"
                    + upgrade.getLevel() + "\n");

            if (upgrade.getType() == UpgradeType.SEGMENT_SIZE) {

                for (Map.Entry<String, Integer> entry :
                        upgrade.getSegmentUpgradeCounts().entrySet()) {

                    writer.write(segmentPrefix + ":"
                            + entry.getKey() + ":"
                            + entry.getValue() + "\n");
                }
            }
        }
    }
}