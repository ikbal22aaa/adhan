package com.salah.awkat;

import org.json.JSONException;
import org.json.JSONObject;

public class ManualMedication {
    private String name;
    private int prayerIndex;
    private int offsetMinutes;

    public ManualMedication(String name, int prayerIndex, int offsetMinutes) {
        this.name = name;
        this.prayerIndex = prayerIndex;
        this.offsetMinutes = offsetMinutes;
    }

    public String getName() {
        return name;
    }

    public int getPrayerIndex() {
        return prayerIndex;
    }

    public int getOffsetMinutes() {
        return offsetMinutes;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("name", name);
        obj.put("prayerIndex", prayerIndex);
        obj.put("offsetMinutes", offsetMinutes);
        return obj;
    }

    public static ManualMedication fromJson(JSONObject obj) throws JSONException {
        return new ManualMedication(
                obj.getString("name"),
                obj.getInt("prayerIndex"),
                obj.getInt("offsetMinutes"));
    }
}