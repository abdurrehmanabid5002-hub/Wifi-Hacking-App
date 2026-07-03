package com.wifi.tool.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.IntegerProperty;

public class WifiNetwork {
    private final StringProperty bssid;
    private final StringProperty essid;
    private final IntegerProperty channel;
    private final StringProperty encryption;
    private final IntegerProperty power;

    public WifiNetwork(String bssid, String essid, int channel, String encryption, int power) {
        this.bssid = new SimpleStringProperty(bssid);
        this.essid = new SimpleStringProperty(essid);
        this.channel = new SimpleIntegerProperty(channel);
        this.encryption = new SimpleStringProperty(encryption);
        this.power = new SimpleIntegerProperty(power);
    }

    public String getBssid() {
        return bssid.get();
    }

    public StringProperty bssidProperty() {
        return bssid;
    }

    public String getEssid() {
        return essid.get();
    }

    public StringProperty essidProperty() {
        return essid;
    }

    public int getChannel() {
        return channel.get();
    }

    public IntegerProperty channelProperty() {
        return channel;
    }

    public String getEncryption() {
        return encryption.get();
    }

    public StringProperty encryptionProperty() {
        return encryption;
    }

    public int getPower() {
        return power.get();
    }

    public IntegerProperty powerProperty() {
        return power;
    }

    @Override
    public String toString() {
        return getEssid() + " (" + getBssid() + ")";
    }
}
