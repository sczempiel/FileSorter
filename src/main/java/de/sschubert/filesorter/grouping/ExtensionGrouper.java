package de.sschubert.filesorter.grouping;

import java.io.File;

import de.sschubert.filesorter.FileHelper;

public class ExtensionGrouper {

	public static File getDestionation(File file, File target) {
		String extension = FileHelper.getFileExtension(file);

		if (extension == null) {
			extension = "other";
		}

		return new File(target, extension);
	}
}