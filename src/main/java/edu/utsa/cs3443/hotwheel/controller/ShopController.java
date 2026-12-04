package edu.utsa.cs3443.hotwheel.controller;

import edu.utsa.cs3443.hotwheel.manager.GameState;
import edu.utsa.cs3443.hotwheel.model.Upgrade;
import edu.utsa.cs3443.hotwheel.model.UpgradeType;
import edu.utsa.cs3443.hotwheel.model.WheelSegment;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import edu.utsa.cs3443.hotwheel.model.Wheel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controls an upgrade shop. It displays upgrades as cards, handles purchases
 * and applies them to the wheel. Used for both the money shop and the prestige
 * shop.
 */
public class ShopController {

    /** Root of the shop. */
    @FXML private VBox shopRoot;
    /** Shows shop status. */
    @FXML private Label statusLabel;
    /** Holds the upgrade cards. */
    @FXML private VBox upgradeListBox;
    /** Shop title. */
    @FXML private Label shopTitleLabel;

    /** Upgrades sold here. */
    private List<Upgrade> upgrades = Collections.emptyList();
    /** Current game state. */
    private GameState gameState;
    /** Runs after a purchase. */
    private Runnable onAfterPurchase;
    /** Segment targeted by size upgrades. */
    private String selectedSegmentLabel = "Platinum";

    /**
     * Sets up the shop's title, upgrades and status text. The shop is disabled
     * while the wheel is spinning or after the run ends.
     *
     * @param gameState current game state
     * @param isPrestigeShop true for the prestige shop
     * @param wheelSpinning true while the wheel spins
     * @param runActive true while the run is active
     * @param onAfterPurchase runs after a purchase
     */
    public void initShop(GameState gameState, boolean isPrestigeShop, BooleanProperty wheelSpinning,
                         BooleanProperty runActive, Runnable onAfterPurchase) {
        this.gameState = gameState;
        this.onAfterPurchase = onAfterPurchase;

        syncSegmentChoices();

        if(shopTitleLabel != null) {
            shopTitleLabel.setText(isPrestigeShop ? "PRESTIGE SHOP" : "HIGH ROLLER SHOP");
        }

        if (shopRoot != null && wheelSpinning != null && runActive != null) {
            shopRoot.disableProperty().bind(wheelSpinning.or(runActive.not()));

            Runnable updateStatus = () -> {
                if (statusLabel == null) return;
                if(!runActive.get()) {
                    statusLabel.setText("Run ended! Shop closed.");
                } else if (wheelSpinning.get()) {
                    statusLabel.setText("Spin in progress...");
                } else {
                    statusLabel.setText("Upgrades available between spins");
                }
            };

            wheelSpinning.addListener((obs, oldVal, newVal) -> updateStatus.run());
            runActive.addListener((obs, oldVal, newVal) -> updateStatus.run());
            updateStatus.run();
        }

        if (isPrestigeShop) {
            upgrades = gameState.getPrestigeUpgrades();
        } else {
            upgrades = gameState.getMoneyUpgrades();
        }
        refreshShop();
    }

    /**
     * Gets the shop's upgrades.
     *
     * @return read-only upgrade list
     */
    public List<Upgrade> getUpgrades() {
        return Collections.unmodifiableList(upgrades);
    }

    /**
     * Makes sure the selected segment still exists on the wheel. If it doesn't,
     * the last segment is selected instead.
     */
    private void syncSegmentChoices() {
        if (gameState != null && gameState.getWheel() != null && gameState.getWheel().getSegments() != null) {
            List<WheelSegment> segments = gameState.getWheel().getSegments();
            if (!segments.isEmpty()) {
                boolean currentStillExists = segments.stream()
                        .anyMatch(s -> s.getLabel().equals(selectedSegmentLabel));
                if (!currentStillExists) {
                    selectedSegmentLabel = segments.get(segments.size() - 1).getLabel();
                }
            }
        }
    }

    /**
     * Gets the selected segment.
     *
     * @return segment label
     */
    public String getSelectedSegmentLabel() {
        return selectedSegmentLabel;
    }

    /**
     * Rebuilds all upgrade cards so levels, costs and button states match the
     * current game state.
     */
    public void refreshShop() {
        if (upgradeListBox == null) return;
        syncSegmentChoices();
        upgradeListBox.getChildren().clear();

        double currentMoney = (gameState != null) ? gameState.getMoney() : 0.0;
        int currentPrestige = (gameState != null) ? gameState.getPrestigePoints() : 0;

        for (Upgrade upgrade : upgrades) {
            upgradeListBox.getChildren().add(buildUpgradeCard(upgrade, currentMoney, currentPrestige));
        }
    }

    /**
     * Builds the card for one upgrade, with its name, level, description and buy
     * buttons. Size upgrades also get a segment picker. Unaffordable buttons are
     * disabled.
     *
     * @param upgrade upgrade to show
     * @param currentMoney player's money
     * @param currentPrestige player's prestige points
     * @return the card
     */
    private VBox buildUpgradeCard(Upgrade upgrade, double currentMoney, int currentPrestige) {
        VBox card = new VBox(8);
        card.getStyleClass().add("upgrade-card");

        HBox headerRow = new HBox(8);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(upgrade.getName() + " (Lv. " + upgrade.getLevel() + ")");
        titleLabel.getStyleClass().add("upgrade-title");
        titleLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerRow.getChildren().addAll(titleLabel, spacer);

        Label descLabel = new Label(upgrade.getDescription());
        descLabel.setWrapText(true);
        descLabel.getStyleClass().add("upgrade-desc");

        card.getChildren().addAll(headerRow, descLabel);

        if (upgrade.getType() == UpgradeType.SEGMENT_SIZE) {
            HBox selectorRow = new HBox(8);
            selectorRow.setAlignment(Pos.CENTER_LEFT);

            Label pickerLabel = new Label("Target Segment:");
            pickerLabel.getStyleClass().add("upgrade-desc");

            ComboBox<String> segmentPicker = new ComboBox<>();
            segmentPicker.setItems(FXCollections.observableArrayList(getAvailableSegmentLabels()));
            segmentPicker.setValue(selectedSegmentLabel);
            segmentPicker.setOnAction(e -> {
                if (segmentPicker.getValue() != null) {
                    selectedSegmentLabel = segmentPicker.getValue();
                }
            });

            selectorRow.getChildren().addAll(pickerLabel, segmentPicker);
            card.getChildren().add(selectorRow);
        }

        HBox buttonRow = new HBox(8);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);

        double moneyCost = upgrade.getCostMoney();
        int prestigeCost = upgrade.getCostPrestige();

        if (moneyCost > 0) {
            Button moneyBuyButton = new Button(String.format("$%.2f", moneyCost));
            moneyBuyButton.getStyleClass().add("casino-buy-btn");
            moneyBuyButton.setMinHeight(36);
            moneyBuyButton.setPrefHeight(36);
            moneyBuyButton.setMinWidth(Button.USE_PREF_SIZE);
            moneyBuyButton.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(moneyBuyButton, Priority.ALWAYS);
            boolean canAffordMoney = gameState != null && currentMoney >= moneyCost;
            moneyBuyButton.setDisable(!canAffordMoney);
            moneyBuyButton.setOnAction(e -> handleBuyWithMoney(upgrade));
            buttonRow.getChildren().add(moneyBuyButton);
        }

        if (prestigeCost > 0) {
            Button prestigeBuyButton = new Button(prestigeCost + " Prestige Point(s)");
            prestigeBuyButton.getStyleClass().add("casino-buy-btn");
            prestigeBuyButton.setMinHeight(36);
            prestigeBuyButton.setPrefHeight(36);
            prestigeBuyButton.setMinWidth(Button.USE_PREF_SIZE);
            prestigeBuyButton.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(prestigeBuyButton, Priority.ALWAYS);
            boolean canAffordPrestige = gameState != null && currentPrestige >= prestigeCost;
            prestigeBuyButton.setDisable(!canAffordPrestige);
            prestigeBuyButton.setOnAction(e -> handleBuyWithPrestige(upgrade));
            buttonRow.getChildren().add(prestigeBuyButton);
        }

        if (!buttonRow.getChildren().isEmpty()) {
            card.getChildren().add(buttonRow);
        }

        return card;
    }

    /**
     * Gets segment labels, or defaults if there are none.
     *
     * @return segment labels
     */
    private List<String> getAvailableSegmentLabels() {
        List<String> labels = new ArrayList<>();
        if (gameState != null && gameState.getWheel() != null && gameState.getWheel().getSegments() != null) {
            for (WheelSegment seg : gameState.getWheel().getSegments()) {
                if (seg != null && seg.getLabel() != null) {
                    labels.add(seg.getLabel());
                }
            }
        }
        if (labels.isEmpty()) {
            labels.add("Bronze");
            labels.add("Silver");
            labels.add("Gold");
            labels.add("Platinum");
        }
        return labels;
    }

    /**
     * Takes the money cost and applies the upgrade, but only if the player can
     * afford it.
     *
     * @param upgrade upgrade to buy
     */
    private void handleBuyWithMoney(Upgrade upgrade) {
        if (gameState == null) return;
        double cost = upgrade.getCostMoney();
        if (cost <= 0 || gameState.getMoney() < cost) return;

        gameState.addMoney(-cost);
        applyPurchasedUpgrade(upgrade);
    }

    /**
     * Takes the prestige cost and applies the upgrade, but only if the player has
     * enough points.
     *
     * @param upgrade upgrade to buy
     */
    private void handleBuyWithPrestige(Upgrade upgrade) {
        if (gameState == null) return;
        int prestigeCost = upgrade.getCostPrestige();
        if (prestigeCost <= 0 || gameState.getPrestigePoints() < prestigeCost) return;

        gameState.setPrestigePoints(gameState.getPrestigePoints() - prestigeCost);
        applyPurchasedUpgrade(upgrade);
    }

    /**
     * Applies the upgrade to the wheel and raises its level. The shop is then
     * refreshed and the after-purchase action runs.
     *
     * @param upgrade purchased upgrade
     */
    private void applyPurchasedUpgrade(Upgrade upgrade) {
        if (gameState == null || gameState.getWheel() == null) {
            return;
        }

        Wheel wheel = gameState.getWheel();
        WheelSegment selectedSegment = null;

        if (upgrade.getType() == UpgradeType.SEGMENT_SIZE) {
            for (WheelSegment segment : wheel.getSegments()) {
                if (segment.getLabel().equals(selectedSegmentLabel)) {
                    selectedSegment = segment;
                    break;
                }
            }

            if (selectedSegment == null) {
                if (statusLabel != null) {
                    statusLabel.setText("Invalid wheel segment selected.");
                }
                return;
            }
        }

        upgrade.applyUpgrade(wheel, selectedSegment);
        upgrade.increaseLevel();


        refreshShop();

        if (onAfterPurchase != null) {
            onAfterPurchase.run();
        }
    }
}