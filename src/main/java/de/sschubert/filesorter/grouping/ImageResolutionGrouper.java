package de.sschubert.filesorter.grouping;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import javax.imageio.stream.ImageInputStream;

import de.sschubert.filesorter.FileHelper;

public class ImageResolutionGrouper {

	public static File getDestionation(File file, File target) throws IOException {
		if(!FileHelper.isImage(file)) {
			return target;
		}

		int maxResolution = getMaxResolution(file);
		String name;

		if (maxResolution <= 16) {
			name = "16x16";
		} else if (maxResolution <= 32) {
			name = "32x32";
		} else if (maxResolution <= 64) {
			name = "64x64";
		} else if (maxResolution <= 128) {
			name = "128x128";
		} else if (maxResolution <= 256) {
			name = "256x256";
		} else if (maxResolution <= 512) {
			name = "512x512";
		} else if (maxResolution <= 1024) {
			name = "1024x1024";
		} else if (maxResolution <= 2048) {
			name = "2048x2048";
		} else if (maxResolution <= 4096) {
			name = "4096x4096";
		} else {
			name = "bigger then 4096";
		}

		return new File(target, name);

	}

	/**
	 * Gets image dimensions for given file
	 * 
	 * @param imgFile image file
	 * @return dimensions of image
	 * @throws IOException if the file is not a known image
	 */
	private static int getMaxResolution(File image) throws IOException {
		String extension = FileHelper.getFileExtension(image);

		Iterator<ImageReader> iter = ImageIO.getImageReadersBySuffix(extension);
		while (iter.hasNext()) {
			ImageReader reader = iter.next();
			try {
				ImageInputStream stream = new FileImageInputStream(image);
				reader.setInput(stream);
				int width = reader.getWidth(reader.getMinIndex());
				int height = reader.getHeight(reader.getMinIndex());

				if (width > height) {
					return width;
				}
				return height;
			} finally {
				reader.dispose();
			}
		}

		throw new IOException("Not a known image file: " + image.getAbsolutePath());
	}
}
