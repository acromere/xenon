package com.acromere.xenon;

import com.acromere.util.FileUtil;
import com.acromere.util.OperatingSystem;
import com.acromere.xenon.task.Task;
import lombok.CustomLog;
import lombok.Getter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * This task makes a copy of the program in a temporary location to be used to
 * update the primary program location. This is needed on some platforms due to
 * locking runtime file resources. The task result is the path to the temporary
 * location.
 */
@Getter
@CustomLog
public class StageUpdaterTask extends Task<Void> {

	private final Xenon program;

	@Getter
	private final Path updaterSource;

	@Getter
	private final Path updaterTarget;

	StageUpdaterTask( Xenon program ) {
		this.program = program;
		this.updaterSource = program.getUpdateManager().getUpdaterSource();
		this.updaterTarget = program.getUpdateManager().getUpdaterTarget();
	}

	@Override
	public Void call() throws Exception {
		if( !Files.exists( updaterSource ) ) {
			log.atWarn().log( "Updater source does not exist: %s", updaterSource );
			return null;
		}

		UpdateManager manager = getProgram().getUpdateManager();

		// Cleanup from prior updates
		removePriorFolders( manager );

		// Create the updater home folders
		Files.createDirectories( updaterTarget );

		// Copy everything needed for the updater
		log.atDebug().log( "Copy %s to %s", updaterSource, updaterTarget );
		if( !FileUtil.copy( updaterSource, updaterTarget ) ) log.atWarn().log( "Failed to stage updater at: %s", updaterTarget );

		// NOTE Do not mark the updater files to be deleted on exit
		// because they need to exist for the updater to start after the JVM exits

		// Fix the permissions on the executable
		Path bin = manager.getUpdaterLauncher();
		if( Files.exists( bin ) ) {
			boolean result = bin.toFile().setExecutable( true, false );
			if( !result ) log.atWarning().log( "Unable to make updater executable: %s", bin );
		} else {
			log.atWarning().log( "Unable to find updater executable: %s", bin );
		}

		// Fix the permission on jspawnhelper
		Path jspawnhelper = updaterTarget.resolve( "lib/runtime/lib/jspawnhelper" );
		if( OperatingSystem.isMac() ) jspawnhelper = updaterTarget.resolve( "Contents/runtime/Contents/Home/lib/jspawnhelper" );
		if( Files.exists( jspawnhelper ) ) {
			boolean result = jspawnhelper.toFile().setExecutable( true, false );
			if( !result ) log.atWarning().log( "Unable to make jspawnhelper executable: %s", jspawnhelper );
		} else {
			log.atWarning().log( "Unable to find jspawnhelper executable: %s", jspawnhelper );
		}

		return null;
	}

	/**
	 * This method cleans up prior invocations of the updater.
	 *
	 * @param manager The update manager
	 * @throws IOException If an error occurs
	 */
	private void removePriorFolders( UpdateManager manager ) throws IOException {
		String prefix = manager.getPrefix();
		if( !Files.exists( manager.getUpdaterTarget() ) ) return;
		try( Stream<Path> paths = Files.list( manager.getUpdaterTarget() ) ) {
			paths.filter( ( p ) -> p.getFileName().toString().startsWith( prefix ) ).forEach( ( p ) -> {
				log.atFine().log( "Delete prior updater file: %s", p.getFileName() );
				try {
					FileUtil.delete( p );
				} catch( IOException exception ) {
					log.atSevere().withCause( exception ).log( "Unable to cleanup prior updater files" );
				}
			} );
		}
	}

}
