package de.sschubert.filesorter;

import java.io.File;
import java.io.IOException;

import de.sschubert.filesorter.grouping.ChildCountGrouper;
import de.sschubert.filesorter.grouping.FileCreationTimeGrouper;
import de.sschubert.filesorter.grouping.ImageResolutionGrouper;

public class FileDestinationCalculator {

	private final MoveRunData data;

	public static FileDestinationCalculator with(MoveRunData data) {
		return new FileDestinationCalculator(data);
	}

	private FileDestinationCalculator(MoveRunData data) {
		this.data = data;
	}

	public File getFileDestination(File source) throws IOException {
		File destination = this.data.getBaseTargetDir();

		if (data.isGroupByExtension()) {
			destination = FileCreationTimeGrouper.getDestionation(source, destination);
		}

		try {
			if (this.data.isGroupFilesByYearAndMonth()) {
				destination = FileCreationTimeGrouper.getDestionation(source, destination);
			}

			if (this.data.isGroupImagesByResolution()) {
				destination = ImageResolutionGrouper.getDestionation(source, destination);
			}
		} catch (IOException e) {
			e.printStackTrace();
			destination = new File(destination, "unknown");
		}

		if (this.data.getFilesPerDir() != null) {
			destination = ChildCountGrouper.getDestionation(source, destination, data);
		}

		return destination;
	}

}
