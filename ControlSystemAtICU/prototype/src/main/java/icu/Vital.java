package icu;

/** The monitored vital signs and the names the Maude model uses for them. */
public enum Vital {
    PRESSURE("bp", "PRESSURE-MONITOR", "pressure", "nurse-treats-pressure"),
    OXYGEN("spo2", "OXYGEN-MONITOR", "oxygen", null),
    PAIN("pain", "PAIN-MONITOR", "pain", "nurse-relieves-pain"),
    HEART("hr", "HEART-MONITOR", "heart", "nurse-checks-heart"),
    TEMPERATURE("temp", "TEMPERATURE-MONITOR", "temperature", "nurse-treats-temperature");

    final String command;
    final String module;
    final String operator;
    final String nurseRule;

    Vital(String command, String module, String operator, String nurseRule) {
        this.command = command;
        this.module = module;
        this.operator = operator;
        this.nurseRule = nurseRule;
    }
}
