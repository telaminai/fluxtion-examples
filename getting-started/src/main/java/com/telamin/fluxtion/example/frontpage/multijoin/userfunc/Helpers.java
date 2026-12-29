/*
 * SPDX-File Copyright: © 2025.  Gregory Higgins
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.telamin.fluxtion.example.frontpage.multijoin.userfunc;


import com.telamin.fluxtion.runtime.flowfunction.groupby.GroupBy;

import java.util.Locale;
import java.util.Comparator;
import java.util.stream.Collectors;

public interface Helpers {


    static GroupBy<String, MachineState> addContact(
            GroupBy<String, MachineState> machineStates,
            GroupBy<LocationCode, SupportContactEvent> supportContacts) {
        machineStates.toMap().forEach((id, state) ->
                state.setSupportContactEvent(supportContacts.toMap().get(state.getLocationCode()))
        );
        return machineStates;
    }

    static void prettyPrintAlarms(AlarmDeltaFilter alarmDeltaFilter) {
        String newAlarms = alarmDeltaFilter.getNewAlarms().values().stream().sorted(Comparator.comparing(MachineState::getId))
                .map(m -> String.format(Locale.ROOT, "'%s@%s',  temp:'%.2f', avgTemp:'%.2f' %s",
                        m.getId(),
                        m.getLocationCode(),
                        m.getCurrentTemperature(),
                        m.getAvgTemperature(),
                        m.getSupportContactEvent()))
                .collect(Collectors.joining(", ", "New alarms: [", "]"));

        String alarmsToClear = alarmDeltaFilter.getAlarmsToClear().stream().sorted().collect(Collectors.joining(", ", "Alarms to clear[", "]"));
        String existingToClear = alarmDeltaFilter.getActiveAlarms().keySet().stream().sorted().collect(Collectors.joining(", ", "Current alarms[", "]"));
        System.out.println("ALARM UPDATE");
        System.out.println(newAlarms);
        System.out.println(alarmsToClear);
        System.out.println(existingToClear);
        System.out.println("------------------------------------\n");
    }
}
