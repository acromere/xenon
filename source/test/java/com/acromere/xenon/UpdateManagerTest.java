package com.acromere.xenon;

import com.acromere.util.OperatingSystem;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class UpdateManagerTest extends ProgramTestCase {

	@Test
	void testRelativizeUpdaterPathStrategyJava17() {
		String binPath = "bin/Xenon";
		String prefix = "mock-updater";

		Path homeFolder = Path.of( "/opt/xenon" );
		Path dataFolder = Path.of( "/home/user/.config/xenon" );

		if( OperatingSystem.isWindows() ) {
			binPath = "Xenon.exe";
			homeFolder = Path.of( "C:\\Program Files\\Xenon" );
			dataFolder = Path.of( "C:\\Users\\user\\.config\\xenon" );
		} else if( OperatingSystem.isMac() ) {
			binPath = "Contents/MacOS/Xenon";
			homeFolder = Path.of( "/Applications/Xenon.app" );
			dataFolder = Path.of( "/Users/user/Library/Application Support/Xenon" );
		} else {
			binPath = "bin/xenon";
		}

		String updaterFolderAppName = OperatingSystem.isMac() ? "Updater.app" : "updater";
		Path updatesFolder = dataFolder.resolve( "updates" );
		Path updaterFolder = updatesFolder.resolve( updaterFolderAppName );
		Path expectedUpdaterLauncher = updaterFolder.resolve( binPath );

		assertThat( UpdateManager.calcUpdaterLauncher( homeFolder, updatesFolder, prefix, "" ) ).isEqualTo( expectedUpdaterLauncher );
	}

}
