package com.acromere.xenon;

import com.acromere.util.OperatingSystem;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class XenonTest extends ProgramTestCase {

	@Test
	void testGetHomeFromLauncherPathForJPackage() {
		if( OperatingSystem.isWindows() ) {
			assertThat( getProgram().getHomeFromLauncherPath() ).isEqualTo( Path.of( SAMPLE_PROGRAM_HOME_WINDOWS ) );
		} else if( OperatingSystem.isMac() ) {
			assertThat( getProgram().getHomeFromLauncherPath() ).isEqualTo( Path.of( SAMPLE_PROGRAM_HOME_MACOS ) );
		} else if( OperatingSystem.isLinux() ) {
			assertThat( getProgram().getHomeFromLauncherPath() ).isEqualTo( Path.of( SAMPLE_PROGRAM_HOME ) );
		}
	}

	@Test
	void combineProfileMode() {
		assertThat( getProgram().combineProfileMode( "profile", "mode" ) ).isEqualTo( "profile-mode" );
		assertThat( getProgram().combineProfileMode( "profile", null ) ).isEqualTo( "profile" );
		assertThat( getProgram().combineProfileMode( null, "mode" ) ).isEqualTo( "mode" );
		assertThat( getProgram().combineProfileMode( null, null ) ).isEqualTo( "" );
	}

	@Test
	void getHomeFromLauncherPath() {
		if( OperatingSystem.isWindows() ) {
			assertThat( getProgram().getHomeFromLauncherPath( SAMPLE_PROGRAM_LAUNCHER_WINDOWS ) ).isEqualTo( Path.of( SAMPLE_PROGRAM_HOME_WINDOWS ) );
		} else if( OperatingSystem.isMac() ) {
			assertThat( getProgram().getHomeFromLauncherPath( SAMPLE_PROGRAM_LAUNCHER_MACOS ) ).isEqualTo( Path.of( SAMPLE_PROGRAM_HOME_MACOS ) );
		} else {
			assertThat( getProgram().getHomeFromLauncherPath( SAMPLE_PROGRAM_LAUNCHER ) ).isEqualTo( Path.of( SAMPLE_PROGRAM_HOME ) );
		}
	}

}