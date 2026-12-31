package com.acromere.xenon.tool.settings;

import com.acromere.xenon.BaseToolUIT;
import com.acromere.xenon.test.ProgramTestConfig;
import com.acromere.zerra.javafx.Fx;

abstract class SettingsToolUIT extends BaseToolUIT {

	void openSettingsTool() throws Exception {
		openToolItems( "#tool-item-program", "#menu-item-settings" );
		Fx.waitFor( ProgramTestConfig.LONG_TIMEOUT );
	}

}
