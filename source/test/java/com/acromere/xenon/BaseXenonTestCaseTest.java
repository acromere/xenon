package com.acromere.xenon;

import com.acromere.util.OperatingSystem;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class BaseXenonTestCaseTest extends BaseXenonTestCase{

	@Test
	void checkAppRoot() {
		if( OperatingSystem.isWindows() ) {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_ROOT ) ).isEqualTo( "C:/Program Files/Xenon" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_ROOT ) ).isEqualTo( "/Applications/Xenon.app" );
		} else {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_ROOT ) ).isEqualTo( "/opt/xenon/bin/Xenon" );
		}
	}

	@Test
	void checkAppPath() {
		if( OperatingSystem.isWindows() ) {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_PATH ) ).isEqualTo( "C:/Program Files/Xenon/Xenon.exe" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_PATH ) ).isEqualTo( "/Applications/Xenon.app/Contents/MacOS/Xenon" );
		} else {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_PATH ) ).isEqualTo( "/opt/xenon/bin/xenon" );
		}
	}

}
