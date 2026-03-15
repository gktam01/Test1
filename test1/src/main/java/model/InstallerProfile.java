package model;

public class InstallerProfile {

    private final String windowTitleKeyword;
    private final String[] acceptButtonTexts;
    private final String[] nextButtonTexts;
    private final String[] installButtonTexts;
    private final String[] finishButtonTexts;
    private final String[] badCheckboxTexts;
    private final long initialWaitMillis;
    private final long stableWaitMillis;
    private final long timeoutMillis;

    public InstallerProfile(String windowTitleKeyword,
                            String[] acceptButtonTexts,
                            String[] nextButtonTexts,
                            String[] installButtonTexts,
                            String[] finishButtonTexts,
                            String[] badCheckboxTexts,
                            long initialWaitMillis,
                            long stableWaitMillis,
                            long timeoutMillis) {
        this.windowTitleKeyword = windowTitleKeyword;
        this.acceptButtonTexts = acceptButtonTexts;
        this.nextButtonTexts = nextButtonTexts;
        this.installButtonTexts = installButtonTexts;
        this.finishButtonTexts = finishButtonTexts;
        this.badCheckboxTexts = badCheckboxTexts;
        this.initialWaitMillis = initialWaitMillis;
        this.stableWaitMillis = stableWaitMillis;
        this.timeoutMillis = timeoutMillis;
    }

    public String getWindowTitleKeyword() {
        return windowTitleKeyword;
    }

    public String[] getAcceptButtonTexts() {
        return acceptButtonTexts;
    }

    public String[] getNextButtonTexts() {
        return nextButtonTexts;
    }

    public String[] getInstallButtonTexts() {
        return installButtonTexts;
    }

    public String[] getFinishButtonTexts() {
        return finishButtonTexts;
    }

    public String[] getBadCheckboxTexts() {
        return badCheckboxTexts;
    }

    public long getInitialWaitMillis() {
        return initialWaitMillis;
    }

    public long getStableWaitMillis() {
        return stableWaitMillis;
    }

    public long getTimeoutMillis() {
        return timeoutMillis;
    }
}