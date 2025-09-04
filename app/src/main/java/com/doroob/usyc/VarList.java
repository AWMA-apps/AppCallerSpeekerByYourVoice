package com.doroob.usyc;

/**
 * Created by user on 17/11/2018.
 */
public class VarList {
    boolean muteMode,repeatBoo;
    int viewType;
    String personName;

    public boolean isMuteMode() {
        return muteMode;
    }

    public void setMuteMode(boolean muteMode) {
        this.muteMode = muteMode;
    }

    public boolean isRepeatBoo() {
        return repeatBoo;
    }

    public void setRepeatBoo(boolean repeatBoo) {
        this.repeatBoo = repeatBoo;
    }

    public int getViewType() {
        return viewType;
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public String getPersonName() {
        return personName;
    }

    public void setPersonName(String personName) {
        this.personName = personName;
    }
}
