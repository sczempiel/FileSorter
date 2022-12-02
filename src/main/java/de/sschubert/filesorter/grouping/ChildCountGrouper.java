package de.sschubert.filesorter.grouping;

import java.io.File;

import de.sschubert.filesorter.MoveRunData;

public class ChildCountGrouper {

	public static File getDestionation(File file, File target, MoveRunData data) {
		String path = target.getAbsolutePath();
		int count = data.getCountPerFolder().getOrDefault(path, 0);
		
		data.getEndRangePerFolder().putIfAbsent(path, data.getFilesPerDir());

		int endRange = data.getEndRangePerFolder().get(path);

		if (endRange == count) {
			endRange += data.getFilesPerDir();
			data.getEndRangePerFolder().put(path, endRange);
		}

		int startRange = endRange - data.getFilesPerDir() + 1;

		data.getCountPerFolder().put(path, count++);

		return new File(target, startRange + "-" + endRange);
	}
}
