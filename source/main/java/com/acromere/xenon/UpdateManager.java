package com.acromere.xenon;

import com.acromere.util.OperatingSystem;
import lombok.Getter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

public class UpdateManager {

	@Getter
	private final Xenon program;

	@Getter
	private final String prefix;

	@Getter
	private final Path updaterSource;

	@Getter
	private final Path updaterTarget;

	@Getter
	private final Path updaterLauncher;

	private StageUpdaterTask stageUpdaterTask;

	public UpdateManager( Xenon program ) {
		this.program = program;
		this.prefix = program.getCard().getArtifact() + "-updater";

		updaterSource = calcUpdaterSource( program.getHomeFolder(), program.getProductManager().getUpdatesFolder(), prefix, program.getMode() );

		updaterTarget = calcUpdaterTarget( program.getHomeFolder(), program.getProductManager().getUpdatesFolder(), prefix, program.getMode() );

		// Linux and Mac launcher is in a /bin folder. Windows is not.
		updaterLauncher = calcUpdaterLauncher( program.getHomeFolder(), program.getProductManager().getUpdatesFolder(), prefix, program.getMode() );
	}

	public static Path calcUpdaterSource( Path home, Path updatesFolder, String prefix, String mode ) {
		return OperatingSystem.getJPackageAppRoot();
	}

	public static Path calcUpdaterTarget( Path home, Path updatesFolder, String prefix, String mode  ) {
//		if( OperatingSystem.isWindows() ) {
//			return updaterLauncher.getParent();
//		} else {
//			return updaterLauncher.getParent().getParent();
//		}
		Path updaterFolder;
		if( XenonMode.DEV.equals( mode ) ) {
			String updaterTarget = "target/" + prefix;
			updaterFolder = Paths.get( System.getProperty( "user.dir" ), updaterTarget );
		} else {
			String updaterAppFolderName = OperatingSystem.isMac() ? "Updater.app" : "updater";
			updaterFolder = updatesFolder.resolve( updaterAppFolderName );
		}
		return updaterFolder;
	}

	public static Path calcUpdaterLauncher( Path home, Path updatesFolder, String prefix, String mode ) {
		// The pre-17 implementation expected java launcher to be a sub-folder of
		// the java home folder. Java home is now in a different location which
		// makes this strategy incorrect. The new strategy should be to relativize
		// the java launcher path against the program home folder.

		final Path updaterLauncher;

		Path javaLauncher = Paths.get( OperatingSystem.getJavaLauncherPath() );
		if( XenonMode.DEV.equals( mode ) ) {
			String updaterTarget = "target/" + prefix;
			Path updaterFolder = Paths.get( System.getProperty( "user.dir" ), updaterTarget );
			updaterLauncher = updaterFolder.resolve( OperatingSystem.getJavaLauncherName() );
		} else if( home.getRoot().equals( javaLauncher.getRoot() ) ) {
			String updaterAppFolderName = OperatingSystem.isMac() ? "Updater.app" : "updater";
			Path updaterFolder = updatesFolder.resolve( updaterAppFolderName );
			updaterLauncher = updaterFolder.resolve( home.relativize( javaLauncher ) );
		} else {
			updaterLauncher = javaLauncher;
		}

		return updaterLauncher;
	}

	public synchronized StageUpdaterTask stageUpdater() {
		if( stageUpdaterTask == null ) getProgram().getTaskManager().submit( stageUpdaterTask = new StageUpdaterTask( getProgram() ) );
		return stageUpdaterTask;
	}

	/**
	 * Should only be called from {@link RestartJob} to ensure the
	 * updater is ready for use.
	 *
	 * @param timeout How long to wait
	 * @param unit The time unit
	 * @throws Exception If an error occurs
	 */
	@SuppressWarnings( "SameParameterValue" )
	void stageUpdaterAndWait( int timeout, TimeUnit unit ) throws Exception {
		stageUpdater().get( timeout, unit );
	}

}
