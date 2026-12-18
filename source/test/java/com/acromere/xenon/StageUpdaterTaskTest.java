package com.acromere.xenon;

import com.acromere.util.OperatingSystem;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class StageUpdaterTaskTest extends BaseFullXenonTestCase {

	@Test
	void testUpdaterSource() {
		StageUpdaterTask task = new StageUpdaterTask( getProgram() );
		Path updaterSource = task.getUpdaterSource();

		if( OperatingSystem.isWindows() ) {
			assertThat( updaterSource.toString() ).endsWith( "Program Files\\Xenon" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( updaterSource.toString() ).endsWith( "Applications/Xenon.app" );
		} else {
			assertThat( updaterSource.toString() ).endsWith( "opt/xenon" );
		}
	}

	@Test
	void testUpdaterTarget() {
		StageUpdaterTask task = new StageUpdaterTask( getProgram() );
		Path updaterTarget = task.getUpdaterTarget();

		if( OperatingSystem.isWindows() ) {
			assertThat( updaterTarget.toString() ).endsWith( "updates\\updater" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( updaterTarget.toString() ).endsWith( "updates/Updater.app" );
		} else {
			assertThat( updaterTarget.toString() ).endsWith( "updates/updater" );
		}
	}

}
