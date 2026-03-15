package service;

import model.InstallerProfile;
import model.SoftwareItem;

public class AutoInstallerEngine {

    private final InstallerAutomationService automationService = new InstallerAutomationService();
    private final WindowsUiAutomationService uiService = new WindowsUiAutomationService();

    public void processInstallerWindow(SoftwareItem item) throws Exception {
        InstallerProfile profile = item.getInstallerProfile();
        if (profile == null) {
            return;
        }

        String title = profile.getWindowTitleKeyword();
        if (title == null || title.isBlank()) {
            return;
        }

        boolean activated = automationService.activateWindowByTitleContains(title);
        if (!activated) {
            return;
        }

        Thread.sleep(1000);

        uiService.uncheckBadCheckboxes(title, profile.getBadCheckboxTexts());

        boolean handled = false;

        if (uiService.clickButtonByWindowTitle(title, profile.getAcceptButtonTexts())) {
            handled = true;
            Thread.sleep(1000);
        }

        uiService.uncheckBadCheckboxes(title, profile.getBadCheckboxTexts());

        if (uiService.clickButtonByWindowTitle(title, profile.getNextButtonTexts())) {
            handled = true;
            Thread.sleep(1000);
        }

        uiService.uncheckBadCheckboxes(title, profile.getBadCheckboxTexts());

        if (uiService.clickButtonByWindowTitle(title, profile.getInstallButtonTexts())) {
            handled = true;
            Thread.sleep(1000);
        }

        uiService.uncheckBadCheckboxes(title, profile.getBadCheckboxTexts());

        if (uiService.clickButtonByWindowTitle(title, profile.getFinishButtonTexts())) {
            handled = true;
            Thread.sleep(1000);
        }

        if (!handled) {
            automationService.pressSingleEnter(300);
        }
    }
}