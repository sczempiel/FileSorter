package de.sschubert.filesorter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FileHelper {
	
	public static String getFileExtension(File file) {
		String[] splitted = file.getName().split("\\.");

		if (splitted.length > 1) {
			return splitted[splitted.length - 1];
		} else {
			return null;
		}
	}
	
	public static boolean isImage(File file) throws IOException {
		String mimetype = Files.probeContentType(file.toPath());
		
		if(mimetype == null) {
			return false;
		}
		
		return mimetype.startsWith("image");
	}
	
}
